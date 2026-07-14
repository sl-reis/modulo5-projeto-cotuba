package br.com.unipds;

import jakarta.enterprise.inject.se.SeContainer;
import jakarta.enterprise.inject.se.SeContainerInitializer;

public class Main {

  void main(String[] args) {
    int exitCode = executar(args);
    if (exitCode != 0) {
      System.exit(exitCode);
    }
  }

  int executar(String[] args) {
    boolean modoVerboso = false;

    try (SeContainer container = SeContainerInitializer.newInstance().initialize()) {
      LeitorOpcoesCLI leitorOpcoesCLI = container.select(LeitorOpcoesCLI.class).get();
      ParametrosCotubaDTO parametrosCotubaDTO = leitorOpcoesCLI.ler(args);
      modoVerboso = parametrosCotubaDTO.isModoVerboso();

      CotubaService cotubaService = container.select(CotubaService.class).get();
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
