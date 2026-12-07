package com.trixie.trixie_music_api.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JSendResponse<T> {

    private String status;
    private T data;
    private String message;

    public static <T> JSendResponse<T> success(T data) {
        return JSendResponse.<T>builder()
                .status("success")
                .data(data)
                .build();
    }

    public static <T> JSendResponse<T> fail(T data) {
        return JSendResponse.<T>builder()
                .status("fail")
                .data(data)
                .build();
    }

    public static <T> JSendResponse<T> error(String message) {
        return JSendResponse.<T>builder()
                .status("error")
                .message(message)
                .build();
    }
}