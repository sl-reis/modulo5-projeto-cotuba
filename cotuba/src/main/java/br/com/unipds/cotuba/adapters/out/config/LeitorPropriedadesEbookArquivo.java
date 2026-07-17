package br.com.unipds.cotuba.adapters.out.config;

import br.com.unipds.cotuba.dto.PropriedadesEbook;
import br.com.unipds.cotuba.ports.out.LeitorPropriedadesEbook;
import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

@ApplicationScoped
public class LeitorPropriedadesEbookArquivo implements LeitorPropriedadesEbook {

  @Override
  public PropriedadesEbook ler(Path diretorioMD) {

    Path arquivoProperties = diretorioMD.resolve("ebook.properties");
    if (!Files.exists(arquivoProperties)) {
      throw new IllegalStateException(
          "Arquivo ebook.properties não encontrado no diretório: " + diretorioMD.toAbsolutePath());
    }

    Properties properties = new Properties();
    try (Reader reader = Files.newBufferedReader(arquivoProperties, StandardCharsets.UTF_8)) {
      properties.load(reader);
    } catch (IOException e) {
      throw new IllegalStateException("Erro ao ler arquivo: " + arquivoProperties, e);
    }

    String propriedadeTitulo = "cotuba.ebook.titulo";
    String propriedadeAutor = "cotuba.ebook.autor";
    String titulo = properties.getProperty(propriedadeTitulo);
    String autor = properties.getProperty(propriedadeAutor);

    validarPropriedade(titulo, propriedadeTitulo);
    validarPropriedade(autor, propriedadeAutor);
    return new PropriedadesEbook(titulo, autor);
  }

  private void validarPropriedade(String valor, String propriedade) {
    if (valor == null || valor.isBlank()) {
      throw new IllegalStateException("Propriedade inválida: " + propriedade);
    }
  }
}
