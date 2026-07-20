package br.com.unipds.cotuba.application;

import br.com.unipds.cotuba.domain.*;
import br.com.unipds.cotuba.dto.ParametrosCotubaDTO;
import br.com.unipds.cotuba.dto.PropriedadesEbook;
import br.com.unipds.cotuba.plugin.CotubaPluginAposGeracao;
import br.com.unipds.cotuba.ports.in.CotubaUseCase;
import br.com.unipds.cotuba.ports.out.GeradorEbook;
import br.com.unipds.cotuba.ports.out.LeitorPropriedadesEbook;
import br.com.unipds.cotuba.ports.out.RenderizadorMarkdown;
import br.com.unipds.cotuba.ports.out.RepositorioMarkdowns;
import br.com.unipds.cotuba.support.FormatoEbookFilter;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.inject.Inject;
import org.jmolecules.ddd.annotation.Service;

import java.util.List;
import java.util.ServiceLoader;

@Service
@ApplicationScoped
public class CotubaService implements CotubaUseCase {

  private final RenderizadorMarkdown renderizadorMarkdown;

  private final LeitorPropriedadesEbook leitorPropriedadesEbook;

  private final RepositorioMarkdowns repositorioMarkdowns;

  private final Instance<GeradorEbook> geradoresEbook;

  @Inject
  public CotubaService(
      RenderizadorMarkdown renderizadorMarkdown,
      LeitorPropriedadesEbook leitorPropriedadesEbook,
      RepositorioMarkdowns repositorioMarkdowns,
      @Any Instance<GeradorEbook> geradoresEbook) {
    this.renderizadorMarkdown = renderizadorMarkdown;
    this.leitorPropriedadesEbook = leitorPropriedadesEbook;
    this.repositorioMarkdowns = repositorioMarkdowns;
    this.geradoresEbook = geradoresEbook;
  }

  @Override
  public void executar(ParametrosCotubaDTO parametrosCotubaDTO) {

    List<Markdown> markdowns = repositorioMarkdowns.buscar(parametrosCotubaDTO.diretorioMD());

    List<Capitulo> capitulos = renderizadorMarkdown.renderizar(markdowns);

    PropriedadesEbook propriedadesEbook =
        leitorPropriedadesEbook.ler(parametrosCotubaDTO.diretorioMD());

    Ebook ebook =
        EbookBuilder.builder()
            .titulo(propriedadesEbook.titulo())
            .autor(propriedadesEbook.autor())
            .capitulos(capitulos)
            .formato(parametrosCotubaDTO.formato())
            .build();

    FormatoEbook formato = ebook.formato();
    GeradorEbook geradorEbook = geradoresEbook.select(FormatoEbookFilter.of(formato)).get();
    geradorEbook.gerar(ebook, parametrosCotubaDTO.arquivoSaida());

    ServiceLoader<CotubaPluginAposGeracao> plugins =
        ServiceLoader.load(CotubaPluginAposGeracao.class);
    for (CotubaPluginAposGeracao cotubaPlugin : plugins) {
      cotubaPlugin.aposGeracao(ebook);
    }
  }
}
