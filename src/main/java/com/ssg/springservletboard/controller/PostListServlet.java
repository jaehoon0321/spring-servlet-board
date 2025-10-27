package com.ssg.springservletboard.controller;

import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

import com.ssg.springservletboard.dto.PostDTO;
// PostService 클래스가 필요합니다.
import com.ssg.springservletboard.service.PostService;
import lombok.extern.log4j.Log4j2;

@WebServlet(name = "postListServlet", urlPatterns = "/posts")
@Log4j2
public class PostListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        log.info("/posts doGet() 메서드 호출: 최신순 목록 조회");


        // PostService.INSTANCE는 PostService 클래스가 enum으로 싱글톤 구현되었을 경우에 사용 가능합니다.
        try {
            List<PostDTO> postDTOList = PostService.INSTANCE.getList(); // 가정: PostService에 getList()가 존재

            req.setCharacterEncoding("UTF-8");
            req.setAttribute("dtoList", postDTOList);
            req.getRequestDispatcher("/WEB-INF/views/list.jsp").forward(req, resp);
        } catch (Exception e) {
            log.error("게시글 목록 조회 중 오류 발생", e);

            throw new ServletException("게시글 목록 조회 오류", e);
        }
    }
}