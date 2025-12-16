package com.marketingkit.linkgo.domain.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

/**
 * Paginated data Domain layer DTO
 *
 * @dateTime 2025/04/14 17:52
 */
@Setter
@Getter
@NoArgsConstructor
public class PageResultReturnDTO<T> implements Serializable {

    private long current;
    private long total;
    private long size;
    private List<T> records;
}
