package br.com.unipds.cotuba.ports.in;

import br.com.unipds.cotuba.dto.ParametrosCotubaDTO;

public interface CotubaUseCase {

  void executar(ParametrosCotubaDTO parametrosCotubaDTO);
}
