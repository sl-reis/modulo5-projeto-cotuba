package br.com.unipds.cotuba.adapters.in.cli;

import br.com.unipds.cotuba.dto.ParametrosCotubaDTO;
import br.com.unipds.cotuba.ports.in.CotubaUseCase;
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
      modoVerboso = parametrosCotubaDTO.modoVerboso();

      CotubaUseCase cotubaUseCase = container.select(CotubaUseCase.class).get();
      cotubaUseCase.executar(parametrosCotubaDTO);

      System.out.println("Arquivo gerado com sucesso: " + parametrosCotubaDTO.arquivoSaida());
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
