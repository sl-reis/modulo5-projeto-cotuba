package br.com.unipds;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.util.List;

@ApplicationScoped
public class CotubaService {

  private final RenderizadorMarkdown renderizadorMarkdown;

  private final LeitorPropriedadesEbook leitorPropriedadesEbook;

  private final RepositorioMarkdowns repositorioMarkdowns;

  private final GeradorEbook geradorPDF;

  private final GeradorEbook geradorEPUB;

  @Inject
  public CotubaService(
      RenderizadorMarkdown renderizadorMarkdown,
      LeitorPropriedadesEbook leitorPropriedadesEbook,
      RepositorioMarkdowns repositorioMarkdowns,
      @Named("geradorPDF") GeradorEbook geradorPDF,
      @Named("geradorEPUB") GeradorEbook geradorEPUB) {
    this.renderizadorMarkdown = renderizadorMarkdown;
    this.leitorPropriedadesEbook = leitorPropriedadesEbook;
    this.repositorioMarkdowns = repositorioMarkdowns;
    this.geradorPDF = geradorPDF;
    this.geradorEPUB = geradorEPUB;
  }

  public void executar(ParametrosCotubaDTO parametrosCotubaDTO) {

    List<Capitulo> capitulos = repositorioMarkdowns.buscar(parametrosCotubaDTO.getDiretorioMD());

    renderizadorMarkdown.renderizar(capitulos);

    Ebook ebook = new Ebook();
    leitorPropriedadesEbook.ler(parametrosCotubaDTO.getDiretorioMD(), ebook);

    ebook.setCapitulos(capitulos);
    ebook.setArquivoSaida(parametrosCotubaDTO.getArquivoSaida());
    ebook.setFormato(parametrosCotubaDTO.getFormato());

    GeradorEbook geradorEbook;
    if (FormatoEbook.PDF.equals(ebook.getFormato())) {
      geradorEbook = geradorPDF;
    } else if (FormatoEbook.EPUB.equals(ebook.getFormato())) {
      geradorEbook = geradorEPUB;
    } else {
      throw new IllegalArgumentException("Formato de ebook não suportado: " + ebook.getFormato());
    }
    geradorEbook.gerar(ebook);
  }
}
