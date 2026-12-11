package br.com.palm.petschedule_api.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.palm.petschedule_api.dto.LoginDTO;
import br.com.palm.petschedule_api.dto.LoginRespostaDTO;
import br.com.palm.petschedule_api.dto.TutorAtualizaDTO;
import br.com.palm.petschedule_api.dto.TutorCadastroDTO;
import br.com.palm.petschedule_api.dto.TutorRespostaDTO;
import br.com.palm.petschedule_api.exception.ResourceNotFoundException;
import br.com.palm.petschedule_api.model.Tutor;
import br.com.palm.petschedule_api.repository.TutorRepository;
import br.com.palm.petschedule_api.security.JwtService;

@Service
public class TutorService {

	@Autowired
    private TutorRepository tutorRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
    private JwtService jwtService;
	
    @Transactional
    public TutorRespostaDTO cadastrar(TutorCadastroDTO dto) {
        if (tutorRepository.existsByEmail(dto.email())) {
            throw new IllegalArgumentException("E-mail já cadastrado no sistema.");
        }

        if (tutorRepository.existsByCpf(dto.cpf())) {
            throw new IllegalArgumentException("CPF já cadastrado no sistema.");
        }

        String senhaCriptografada = passwordEncoder.encode(dto.senha());
        
        Tutor tutor = new Tutor(
            dto.nome(),
            dto.email(),
            dto.cpf(),
            dto.telefone(),
            senhaCriptografada
        );

        Tutor tutorSalvo = tutorRepository.save(tutor);
        return TutorRespostaDTO.toDTO(tutorSalvo);
    }
    
    @Transactional
    public TutorRespostaDTO atualizar(Long id, TutorAtualizaDTO dto) {
        Tutor tutor = tutorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor não encontrado com o ID: " + id));

        if (tutorRepository.existsByCpfAndIdNot(dto.cpf(), id)) {
            throw new IllegalArgumentException("O CPF informado já está em uso por outro tutor.");
        }

        tutor.setNome(dto.nome());
        tutor.setCpf(dto.cpf());
        tutor.setTelefone(dto.telefone());

        Tutor tutorAtualizado = tutorRepository.save(tutor);
        return TutorRespostaDTO.toDTO(tutorAtualizado);
    }
    
    @Transactional
    public void remover(Long id) {
        if (!tutorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Tutor não encontrado com o ID: " + id);
        }
        tutorRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<TutorRespostaDTO> listarTodos() {
        return tutorRepository.findAll()
                .stream()
                .map(TutorRespostaDTO::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public TutorRespostaDTO buscarPorId(Long id) {
        Tutor tutor = tutorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor não encontrado com o ID: " + id));
        return TutorRespostaDTO.toDTO(tutor);
    }

    @Transactional(readOnly = true)
    public LoginRespostaDTO autenticar(LoginDTO dto) {
        Tutor tutor = tutorRepository.findByEmail(dto.email())
                .orElseThrow(() -> new IllegalArgumentException("E-mail inválido ou não cadastrado."));

        if (!passwordEncoder.matches(dto.senha(), tutor.getSenha())) {
            throw new IllegalArgumentException("E-mail ou senha inválidos.");
        }

        String token = jwtService.gerarToken(tutor);
        return new LoginRespostaDTO(token, TutorRespostaDTO.toDTO(tutor));
    }
}