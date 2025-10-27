package com.ssg.springservletboard.dao;

import com.ssg.springservletboard.domain.PostVO;
import com.ssg.springservletboard.util.DBUtil; // DB 연결 유틸리티
import lombok.extern.log4j.Log4j2;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.time.LocalDateTime;

// enum을 이용한 싱글톤 패턴과 PostDAO 인터페이스 구현
@Log4j2
public enum PostDAOImpl implements PostDAO {

    INSTANCE;

    // --- 헬퍼 메소드 ---

    // Timestamp를 LocalDateTime으로 안전하게 변환하는 헬퍼 메소드
    private LocalDateTime getLocalDateTime(ResultSet rs, String columnName) throws SQLException {
        Timestamp ts = rs.getTimestamp(columnName);
        return ts != null ? ts.toLocalDateTime() : null;
    }

    // --- CRUD 구현 ---

    /**
     * 전체 게시글 목록을 DB에서 조회합니다.
     * @return PostVO 리스트 (DB 테이블: board_post)
     */
    @Override
    public List<PostVO> findAll() {
        log.info("DAO: DB에서 전체 게시글 조회 시작");
        String sql = "SELECT post_id, title, content, writer, passphrase, created_at, updated_at FROM board_post ORDER BY created_at DESC";
        List<PostVO> postList = new ArrayList<>();

        try (Connection connection = DBUtil.INSTANCE.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                PostVO postVO = PostVO.builder()
                        .postId(rs.getLong("post_id"))
                        .title(rs.getString("title"))
                        .content(rs.getString("content"))
                        .writer(rs.getString("writer"))
                        .passphrase(rs.getString("passphrase"))
                        .createdAt(getLocalDateTime(rs, "created_at"))
                        .updatedAt(getLocalDateTime(rs, "updated_at"))
                        .build();
                postList.add(postVO);
            }
            log.info("DAO: 조회된 게시글 수: {}", postList.size());
        } catch (Exception e) {
            log.error("findAll 에러 발생: {}", e.getMessage(), e);
            // 런타임 예외로 감싸서 Service 계층으로 전파
            throw new RuntimeException("DB 조회 오류 발생", e);
        }
        return postList;
    }

    /**
     * ID를 사용하여 특정 게시글을 조회합니다.
     */
    @Override
    public Optional<PostVO> findById(long id) {
        log.info("DAO: ID로 게시글 조회 - ID: {}", id);
        String sql = "SELECT post_id, title, content, writer, passphrase, created_at, updated_at FROM board_post WHERE post_id = ?";
        PostVO postVO = null;

        try (Connection connection = DBUtil.INSTANCE.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    postVO = PostVO.builder()
                            .postId(rs.getLong("post_id"))
                            .title(rs.getString("title"))
                            .content(rs.getString("content"))
                            .writer(rs.getString("writer"))
                            .passphrase(rs.getString("passphrase"))
                            .createdAt(getLocalDateTime(rs, "created_at"))
                            .updatedAt(getLocalDateTime(rs, "updated_at"))
                            .build();
                }
            }
        } catch (Exception e) {
            log.error("findById 에러 발생: {}", e.getMessage(), e);
            throw new RuntimeException("DB 조회 오류 발생", e);
        }
        return Optional.ofNullable(postVO);
    }

    /**
     * 새로운 게시글을 저장합니다. (auto-increment된 ID 반환)
     */
    @Override
    public long save(PostVO post) {
        log.info("DAO: 게시글 저장 시작 - Title: {}", post.getTitle());
        String sql = "INSERT INTO board_post (title, content, writer, passphrase, created_at, updated_at) VALUES (?, ?, ?, ?, NOW(), NOW())";
        long newId = 0L;

        try (Connection connection = DBUtil.INSTANCE.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, post.getTitle());
            pstmt.setString(2, post.getContent());
            pstmt.setString(3, post.getWriter());
            pstmt.setString(4, post.getPassphrase());
            pstmt.executeUpdate();

            // 생성된 ID 가져오기
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    newId = rs.getLong(1);
                    log.info("DAO: 게시글 저장 성공 - 신규 ID: {}", newId);
                }
            }
        } catch (Exception e) {
            log.error("save 에러 발생: {}", e.getMessage(), e);
            throw new RuntimeException("DB 저장 오류 발생", e);
        }
        return newId;
    }

    /**
     * 기존 게시글을 수정합니다.
     */
    @Override
    public boolean update(PostVO post) {
        log.info("DAO: 게시글 수정 - ID: {}", post.getPostId());
        String sql = "UPDATE board_post SET title = ?, content = ?, updated_at = NOW() WHERE post_id = ?";

        try (Connection connection = DBUtil.INSTANCE.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, post.getTitle());
            pstmt.setString(2, post.getContent());
            pstmt.setLong(3, post.getPostId());

            int count = pstmt.executeUpdate();
            return count == 1;
        } catch (Exception e) {
            log.error("update 에러 발생: {}", e.getMessage(), e);
            throw new RuntimeException("DB 수정 오류 발생", e);
        }
    }

    /**
     * 게시글을 삭제합니다.
     */
    @Override
    public boolean delete(long id) {
        log.info("DAO: 게시글 삭제 - ID: {}", id);
        String sql = "DELETE FROM board_post WHERE post_id = ?";

        try (Connection connection = DBUtil.INSTANCE.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setLong(1, id);

            int count = pstmt.executeUpdate();
            return count == 1;
        } catch (Exception e) {
            log.error("delete 에러 발생: {}", e.getMessage(), e);
            throw new RuntimeException("DB 삭제 오류 발생", e);
        }
    }

    /**
     * 게시글의 패스워드(passphrase)를 확인합니다.
     */
    @Override
    public boolean checkPassphrase(long id, String passphrase) {
        log.info("DAO: 패스워드 확인 - ID: {}", id);
        String sql = "SELECT COUNT(*) FROM board_post WHERE post_id = ? AND passphrase = ?";
        int count = 0;

        try (Connection connection = DBUtil.INSTANCE.getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setLong(1, id);
            pstmt.setString(2, passphrase);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    count = rs.getInt(1);
                }
            }
        } catch (Exception e) {
            log.error("checkPassphrase 에러 발생: {}", e.getMessage(), e);
            throw new RuntimeException("DB 확인 오류 발생", e);
        }
        return count == 1;
    }
}
