package my.example.demo.nplusone.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class BookDto {
    private final Long id;
    private final String title;
}
