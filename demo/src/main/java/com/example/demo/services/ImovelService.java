	package com.example.demo.services;
	
	import java.time.LocalDateTime;
	import java.util.List;
	import java.util.Optional;
	import java.nio.file.Files;
	import java.nio.file.Path;
	
	import org.springframework.stereotype.Service;
	import org.springframework.transaction.annotation.Transactional;
	
	import com.example.demo.models.ImovelModel;
	import com.example.demo.models.FotoImovelModel;
	import com.example.demo.repositories.ContratoRepository;
	import com.example.demo.repositories.FavoritoRepository;
	import com.example.demo.repositories.FotoImovelRepository;
	import com.example.demo.repositories.ImovelRepository;
	import com.example.demo.repositories.OfertaRepository;
	
	@Service
	public class ImovelService {
	    private final ImovelRepository repository;
	    private final FotoImovelRepository fotoRepository;
	    private final FavoritoRepository favoritoRepository;
	    private final OfertaRepository ofertaRepository;
	    private final ContratoRepository contratoRepository;
	
	    public ImovelService(
	            ImovelRepository repository,
	            FotoImovelRepository fotoRepository,
	            FavoritoRepository favoritoRepository,
	            OfertaRepository ofertaRepository,
	            ContratoRepository contratoRepository) {
	        this.repository = repository;
	        this.fotoRepository = fotoRepository;
	        this.favoritoRepository = favoritoRepository;
	        this.ofertaRepository = ofertaRepository;
	        this.contratoRepository = contratoRepository;
	    }
	
	    public List<ImovelModel> getAll() {
	        List<ImovelModel> list = repository.findAll();
	        return list;
	    }
	
	    public ImovelModel find(Integer id) {
	        Optional<ImovelModel> model = repository.findById(id);
	        return model.orElse(null);
	    }

	    public ImovelModel findWithDetails(Integer id) {
	        return repository.findByIdWithDetails(id).orElse(null);
	    }

	    public ImovelModel insert(ImovelModel model) {
	        return repository.save(model);
	    }
	 
	    public ImovelModel update(ImovelModel model) {
	        if (model == null || model.getId() == null) {
	            return null;
	        }
	
	        ImovelModel existente = find(model.getId());
	        if (existente == null) {
	            return null;
	        }

	        model.setCreatedAt(existente.getCreatedAt());
	        model.setUsuarioId(existente.getUsuarioId());
	        model.setUpdatedAt(LocalDateTime.now());
	        return repository.save(model);

	    }

	    public ImovelModel updateStatus(Integer id, String status) {
	        ImovelModel model = find(id);
	        if (model == null) {
	            return null;
	        }
	        model.setStatus(status);
	        return repository.save(model);
	    }
	
	    @Transactional
	    public void delete(Integer id) {
	        List<FotoImovelModel> fotos = fotoRepository.findByImovel_Id(id);

	        contratoRepository.deleteByOfertaImovelId(id);
	        ofertaRepository.deleteByImovelId(id);
	        favoritoRepository.deleteByImovelId(id);
	        fotoRepository.deleteByImovel_Id(id);
	        repository.deleteById(id);

	        fotos.forEach(foto -> {
	            if (foto.getCaminho() == null || foto.getCaminho().isBlank()) {
	                return;
	            }

	            try {
	                Files.deleteIfExists(Path.of(foto.getCaminho()));
	            } catch (Exception ignored) {
	                // A exclusao do banco ja foi concluida; arquivo restante nao bloqueia o anuncio.
	            }
	        });
	    }
	}
	