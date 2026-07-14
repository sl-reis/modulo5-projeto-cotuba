package br.com.unipds;

import jakarta.enterprise.context.ApplicationScoped;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
@FormatoEbookQualifier(FormatoEbook.HTML)
public class GeradorHTML implements GeradorEbook {

  @Override
  public void gerar(Ebook ebook) {
    Path arquivoSaida = ebook.getArquivoSaida();
    try {
      Path diretorioHTML = Files.createDirectory(arquivoSaida);
      int i = 1;
      Map<Capitulo, Path> capituloParaArquivoHTML = new LinkedHashMap<>();
      for (Capitulo capitulo : ebook.getCapitulos()) {
        String nomeArquivoHTML = obterNomeArquivoHTML(i, capitulo);
        Path arquivoHTML = diretorioHTML.resolve(nomeArquivoHTML);
        capituloParaArquivoHTML.put(capitulo, arquivoHTML);
        escreveArquivoHTML(capitulo, arquivoHTML);
        i++;
      }
      escreverSumario(ebook, diretorioHTML, capituloParaArquivoHTML);

    } catch (IOException e) {
      throw new IllegalStateException("Erro ao criar ebook HTML: " + arquivoSaida, e);
    }
  }

  private void escreverSumario(
      Ebook ebook, Path diretorioHTML, Map<Capitulo, Path> capituloParaArquivoHTML)
      throws IOException {
    String itensSumarioHTML =
        ebook.getCapitulos().stream()
            .map(
                capitulo -> {
                  return """
                  <li><a href="%s">%s</a></li>
                    """
                      .formatted(
                          capituloParaArquivoHTML.get(capitulo).getFileName(),
                          capitulo.getTitulo());
                })
            .collect(Collectors.joining());

    String sumarioHTML =
        """
                  <!DOCTYPE html>
                  <html lang="pt-BR">
                  <head>
                    <meta charset="UTF-8">
                    <title>%s</title>
                  </head>
                  <body>
                    <h1>%s</h1>
                    <h2>Por: %s</h2>
                    <h3>Sumário</h3>
                    <ul>
                    %s
                    </ul>
                  </body>
                  </html>
                  """
            .formatted(ebook.getTitulo(), ebook.getTitulo(), ebook.getAutor(), itensSumarioHTML);
    Path arquivoIndex = diretorioHTML.resolve("index.html");
    Files.writeString(arquivoIndex, sumarioHTML, StandardCharsets.UTF_8);
  }

  private void escreveArquivoHTML(Capitulo capitulo, Path arquivoHTML) throws IOException {
    String html =
        """
                  <!DOCTYPE html>
                  <html lang="pt-BR">
                  <head>
                    <meta charset="UTF-8">
                    <title>%s</title>
                  </head>
                  <body>
                    %s
                  </body>
                  </html>
                  """
            .formatted(capitulo.getTitulo(), capitulo.getHtml());
    Files.writeString(arquivoHTML, html, StandardCharsets.UTF_8);
  }

  private String obterNomeArquivoHTML(int i, Capitulo capitulo) {
    String tituloLimpo = capitulo.getTitulo().toLowerCase().replaceAll("\\W", "");
    return "%02d-%s.html".formatted(i, tituloLimpo);
  }
}
