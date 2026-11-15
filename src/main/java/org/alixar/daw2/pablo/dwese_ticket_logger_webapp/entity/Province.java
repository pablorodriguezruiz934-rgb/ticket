package org.alixar.daw2.pablo.dwese_ticket_logger_webapp.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class Province {

    private Long id;

    @NotBlank(message = "{msg.province.code.notEmpty}")
    @Size(max = 2, message = "{msg.province.code.size}")
    private String code;

    @NotBlank(message = "{msg.province.name.notEmpty}")
    @Size(max = 100, message = "{msg.province.name.size}")
    private String name;


    @NotNull(message = "{msg.province.region.notNull}")
    private Long id_region;


    public Province(String code, String name, Long id_region) {
        this.code = code;
        this.name = name;
        this.id_region = id_region;
    }
}