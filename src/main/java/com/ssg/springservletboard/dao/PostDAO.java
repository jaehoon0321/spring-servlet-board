package com.ssg.springservletboard.dao;

import com.ssg.springservletboard.domain.PostVO;

import java.util.List;
import java.util.Optional;

public interface PostDAO {

    // 정적(static) 키워드를 제거하여 일반적인 추상 메소드로 정의
    List<PostVO> findAll();

    Optional<PostVO> findById(long id);
    long save(PostVO post);
    boolean  update(PostVO post);
    boolean  delete(long id);
    boolean checkPassphrase(long id, String passphrase);
}
