module cotuba.plugin {
  uses br.com.unipds.cotuba.plugin.CotubaPluginAposGeracao;
  uses br.com.unipds.cotuba.plugin.CotubaPluginAposRenderizacao;

  requires cotuba.domain;

  exports br.com.unipds.cotuba.plugin;
}
