package br.com.unipds;

public class Main {

  void main(String[] args) {
    int exitCode = executar(args);
    if (exitCode != 0) {
      System.exit(exitCode);
    }
  }

  int executar(String[] args) {
    boolean modoVerboso = false;
    try {
      LeitorOpcoesCLI leitorOpcoesCLI = new LeitorOpcoesCLI();
      ParametrosCotubaDTO parametrosCotubaDTO = leitorOpcoesCLI.ler(args);
      modoVerboso = parametrosCotubaDTO.isModoVerboso();

      CotubaService cotubaService = new CotubaService();
      cotubaService.executar(parametrosCotubaDTO);

      System.out.println("Arquivo gerado com sucesso: " + parametrosCotubaDTO.getArquivoSaida());
      return 0;

    } catch (Exception ex) {
      System.err.println(ex.getMessage());
      if (modoVerboso) {
        System.err.println();
        ex.printStackTrace();
      }
      return 1;
    }
  }
}
