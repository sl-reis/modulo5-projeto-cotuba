package br.com.unipds.cotuba.adapters.out.epub;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import br.com.unipds.cotuba.support.FormatoEbookQualifier;
import br.com.unipds.cotuba.domain.Ebook;
import br.com.unipds.cotuba.domain.FormatoEbook;
import br.com.unipds.cotuba.ports.out.GeradorEbook;
import jakarta.enterprise.context.ApplicationScoped;
import nl.siegmann.epublib.domain.Author;
import nl.siegmann.epublib.domain.Book;
import nl.siegmann.epublib.domain.GuideReference;
import nl.siegmann.epublib.domain.Resource;
import nl.siegmann.epublib.epub.EpubWriter;
import nl.siegmann.epublib.service.MediatypeService;

@ApplicationScoped
@FormatoEbookQualifier(FormatoEbook.EPUB)
public class GeradorEPUB implements GeradorEbook {

  public void gerar(Ebook ebook, Path arquivoSaida) {
    try {
      var epub = new Book();

      epub.getMetadata().addTitle(ebook.titulo());
      epub.getMetadata().addAuthor(new Author(ebook.autor()));

      boolean[] ehPrimeiroCapitulo = {true};

      ebook
          .capitulos()
          .forEach(
              capitulo -> {
                String html = capitulo.html();
                String tituloCapitulo = escapeXhtml(capitulo.titulo());
                String epubHtml =
                    """
                                                                <html xmlns="http://www.w3.org/1999/xhtml">
                                                                  <head>
                                                                    <title>%s</title>
                                                                  </head>
                                                                  <body>
                                                                    %s
                                                                  </body>
                                                                </html>
                                                              """
                        .formatted(tituloCapitulo, html);
                var chapter = new Resource(epubHtml.getBytes(), MediatypeService.XHTML);
                epub.addSection(tituloCapitulo, chapter);

                if (ehPrimeiroCapitulo[0]) {
                  epub.getGuide()
                      .addReference(new GuideReference(chapter, "text", "Start Reading"));
                  ehPrimeiroCapitulo[0] = false;
                }
              });

      var epubWriter = new EpubWriter();

      try {
        epubWriter.write(epub, Files.newOutputStream(arquivoSaida));
      } catch (IOException ex) {
        throw new IllegalStateException(
            "Erro ao criar arquivo EPUB: " + arquivoSaida.toAbsolutePath(), ex);
      }

    } catch (Exception ex) {
      throw new IllegalStateException("Erro ao gerar EPUB: " + arquivoSaida.toAbsolutePath(), ex);
    }
  }

  private String escapeXhtml(String s) {
    if (s == null) return "";
    return s.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;");
  }
}
