package br.com.palm.petschedule_api.dto;

public record LoginRespostaDTO(
        String token,
        TutorRespostaDTO tutor
) {}