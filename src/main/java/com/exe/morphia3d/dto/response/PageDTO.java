package com.exe.morphia3d.dto.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.function.Function;

@Getter
@Setter
@NoArgsConstructor
public class PageDTO<T> {

    private int size;
    private int page;
    private int totalPages;
    private long totalElements;
    private boolean first;
    private boolean last;
    private List<T> content;

    public static <E, T> PageDTO<T> from(java.util.stream.Stream<E> source, Function<E, T> mapper,
                                         int page, int size, long totalElements, int totalPages,
                                         boolean first, boolean last) {
        PageDTO<T> dto = new PageDTO<>();
        dto.page = page;
        dto.size = size;
        dto.totalElements = totalElements;
        dto.totalPages = totalPages;
        dto.first = first;
        dto.last = last;
        dto.content = source.map(mapper).toList();
        return dto;
    }
}
