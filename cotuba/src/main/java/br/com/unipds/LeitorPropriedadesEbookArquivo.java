package br.com.unipds;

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
  public void ler(Path diretorioMD, Ebook ebook) {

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
    ebook.setTitulo(titulo);
    validarPropriedade(autor, propriedadeAutor);
    ebook.setAutor(autor);
  }

  private void validarPropriedade(String valor, String propriedade) {
    if (valor == null || valor.isBlank()) {
      throw new IllegalStateException("Propriedade inválida: " + propriedade);
    }
  }
}
