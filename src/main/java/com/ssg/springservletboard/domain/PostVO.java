package com.ssg.springservletboard.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;
import lombok.NoArgsConstructor; // ModelMapper 오류 해결을 위해 추가
import lombok.AllArgsConstructor; // Builder와 함께 사용하기 위해 추가
import java.time.LocalDateTime;


@Getter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class PostVO {

    private Long postId;
    private String title;
    private String content;
    private String writer;
    private String passphrase;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}