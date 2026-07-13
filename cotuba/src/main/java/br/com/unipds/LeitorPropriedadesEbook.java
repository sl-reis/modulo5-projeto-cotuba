package br.com.unipds;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class LeitorPropriedadesEbook {

  public void ler(Path diretorioMD, Ebook ebook) {

    Path arquivoProperties = diretorioMD.resolve("ebook.properties");
    if (!Files.exists(arquivoProperties)) {
      throw new IllegalStateException(
          "Arquivo ebook.properties não encontrado no diretório: " + diretorioMD.toAbsolutePath());
    }

    Properties properties = new Properties();
    try (InputStream in = Files.newInputStream(arquivoProperties)) {
      properties.load(in);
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
