package com.comerce.romeiro.romeiro.service;

import com.comerce.romeiro.romeiro.dto.ViaCepResponseDto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class EnderecoService {

    private final RestTemplate restTemplate;

    public EnderecoService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Busca um endereço na API ViaCEP a partir de um CEP.
     *
     * @param cep O CEP a ser consultado (pode conter máscara).
     * @return Um DTO com os dados do endereço.
     * @throws EntityNotFoundException se o CEP não for encontrado.
     * @throws IllegalArgumentException se o CEP for inválido.
     */
    public ViaCepResponseDto buscarEnderecoPorCep(String cep) {
        String cepSanitizado = cep.replaceAll("\\D", "");
        if (cepSanitizado.length() != 8) {
            throw new IllegalArgumentException("Formato de CEP inválido.");
        }

        String url = "https://viacep.com.br/ws/" + cepSanitizado + "/json/";
        ViaCepResponseDto response = restTemplate.getForObject(url, ViaCepResponseDto.class);

        if (response == null || response.isErro()) {
            throw new EntityNotFoundException("CEP não encontrado: " + cep);
        }

        return response;
    }
}