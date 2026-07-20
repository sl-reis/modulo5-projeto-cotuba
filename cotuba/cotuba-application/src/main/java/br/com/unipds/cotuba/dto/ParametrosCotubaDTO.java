package br.com.unipds.cotuba.dto;

import br.com.unipds.cotuba.domain.FormatoEbook;

import java.nio.file.Path;

public record ParametrosCotubaDTO(
    Path diretorioMD, FormatoEbook formato, Path arquivoSaida, boolean modoVerboso) {

  ParametrosCotubaDTO(Path diretorioMD, FormatoEbook formato, Path arquivoSaida) {
    this(diretorioMD, formato, arquivoSaida, false);
  }
}
