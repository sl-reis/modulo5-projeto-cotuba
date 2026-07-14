package br.com.unipds;

import java.nio.file.Path;
import java.util.List;

public interface RepositorioMarkdowns {
  public List<Capitulo> buscar(Path diretorioMD);
}
