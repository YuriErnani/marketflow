package br.com.marketflow.catalog.dto;

import jakarta.validation.constraints.NotNull;

public record ProductStatusRequestDTO(

        @NotNull
        Boolean active

) {}