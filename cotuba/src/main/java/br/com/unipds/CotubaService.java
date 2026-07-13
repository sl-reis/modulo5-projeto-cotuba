package br.com.unipds;

import java.util.List;

public class CotubaService {

  public void executar(ParametrosCotubaDTO parametrosCotubaDTO) {
    RenderizadorMarkdown renderizadorMarkdown = new RenderizadorMarkdown();
    List<Capitulo> capitulos =
        renderizadorMarkdown.renderizar(parametrosCotubaDTO.getDiretorioMD());

    Ebook ebook = new Ebook();
    LeitorPropriedadesEbook leitorPropriedadesEbook = new LeitorPropriedadesEbook();
    leitorPropriedadesEbook.ler(parametrosCotubaDTO.getDiretorioMD(), ebook);

    ebook.setCapitulos(capitulos);
    ebook.setArquivoSaida(parametrosCotubaDTO.getArquivoSaida());
    ebook.setFormato(parametrosCotubaDTO.getFormato());

    if (FormatoEbook.PDF.equals(ebook.getFormato())) {
      GeradorPDF geradorPDF = new GeradorPDF();
      geradorPDF.gerarPDF(ebook);
    } else if (FormatoEbook.EPUB.equals(ebook.getFormato())) {
      GeradorEPUB geradorEPUB = new GeradorEPUB();
      geradorEPUB.gerarEpub(ebook);
    }
  }
}
