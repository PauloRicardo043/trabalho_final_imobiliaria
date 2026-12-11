package com.example.demo.services;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.InOrder;

import com.example.demo.models.FotoImovelModel;
import com.example.demo.repositories.ContratoRepository;
import com.example.demo.repositories.FavoritoRepository;
import com.example.demo.repositories.FotoImovelRepository;
import com.example.demo.repositories.ImovelRepository;
import com.example.demo.repositories.OfertaRepository;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ImovelServiceTest {

    @Mock
    private ImovelRepository imovelRepository;

    @Mock
    private FotoImovelRepository fotoRepository;

    @Mock
    private FavoritoRepository favoritoRepository;

    @Mock
    private OfertaRepository ofertaRepository;

    @Mock
    private ContratoRepository contratoRepository;

    @TempDir
    Path tempDir;

    @Test
    void deveExcluirDependenciasAntesDoImovel() throws Exception {
        Path foto = Files.writeString(tempDir.resolve("casa.jpg"), "foto");
        FotoImovelModel fotoImovel = new FotoImovelModel();
        fotoImovel.setCaminho(foto.toString());

        when(fotoRepository.findByImovel_Id(10)).thenReturn(List.of(fotoImovel));

        ImovelService service = new ImovelService(
                imovelRepository,
                fotoRepository,
                favoritoRepository,
                ofertaRepository,
                contratoRepository);

        service.delete(10);

        InOrder ordem = inOrder(
                contratoRepository,
                ofertaRepository,
                favoritoRepository,
                fotoRepository,
                imovelRepository);
        ordem.verify(contratoRepository).deleteByOfertaImovelId(10);
        ordem.verify(ofertaRepository).deleteByImovelId(10);
        ordem.verify(favoritoRepository).deleteByImovelId(10);
        ordem.verify(fotoRepository).deleteByImovel_Id(10);
        ordem.verify(imovelRepository).deleteById(10);

        verify(fotoRepository).findByImovel_Id(10);
        org.junit.jupiter.api.Assertions.assertFalse(Files.exists(foto));
    }
}
