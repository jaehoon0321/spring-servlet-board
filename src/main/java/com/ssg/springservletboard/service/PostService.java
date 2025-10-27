package com.ssg.springservletboard.service;

import com.ssg.springservletboard.dao.PostDAO;
import com.ssg.springservletboard.dao.PostDAOImpl; // DAO 구현체 import
import com.ssg.springservletboard.domain.PostVO;
import com.ssg.springservletboard.dto.PostDTO;
import com.ssg.springservletboard.util.MapperUtil; // ModelMapper 유틸 import
import lombok.extern.log4j.Log4j2;
import org.modelmapper.ModelMapper; // ModelMapper import

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;


// enum을 이용한 싱글톤 패턴 적용 (스레드 안전)
@Log4j2
public enum PostService {
    INSTANCE;

    // 1. 필요한 의존성 필드를 private final로 선언
    // DAO 인터페이스와 DTO-VO 변환을 위한 ModelMapper가 필요합니다.
    private final PostDAO postDAO;
    private final ModelMapper modelMapper;


    PostService() {
        // DAO 인터페이스의 실제 구현체인 PostDAOImpl을 인스턴스화하여 주입
        this.postDAO = new PostDAOImpl();


        this.modelMapper = MapperUtil.INSTANCE.get();
    }



    public List<PostDTO> getList() {
        log.info("게시글 목록 조회 서비스 호출");

        // DAO 인스턴스를 통해 DB 조회 요청
        List<PostVO> postList = postDAO.findAll();

        // VO 리스트를 DTO로 변환하고, postId를 기준으로 역순(최신순) 정렬합니다.
        return postList.stream()
                .map(postVO -> modelMapper.map(postVO, PostDTO.class)) // VO -> DTO 변환
                .sorted(Comparator.comparing(PostDTO::getPostId).reversed()) // 최신순 정렬
                .collect(Collectors.toList());
    }
}