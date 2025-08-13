package br.com.bank.retention.application.controller.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MailingDTO {

    @JsonProperty("NU")
    @EqualsAndHashCode.Include
    private Long uniqueNumber;

    @JsonProperty("nome")
    private String name;

    @JsonProperty("email")
    private String email;

    @JsonProperty("idade")
    private Integer age;

    @JsonProperty("telefones")
    private String phones;

    @JsonProperty("ativo")
    private String active;
}
