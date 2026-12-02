
package com.gamecommunity.common.security;

import com.gamecommunity.common.exception.ResourceErrors;
import com.gamecommunity.member.entity.AppUser;

/**
 * 게시글과 댓글에서 공통으로 사용하는 권한 검사 클래스
 */
public final class ContentPermissions {

    // 별도의 객체 생성 없이 정적 메서드만 사용하도록 생성자 제한
    private ContentPermissions() {}

    // 콘텐츠 작성자 본인인지 확인
    public static void requireAuthor(AppUser author, AppUser actor) {

        // 작성자와 현재 사용자의 ID가 다르면 접근 권한 예외 발생
        if (!author.getId().equals(actor.getId())) throw ResourceErrors.forbidden();
    }

    // 콘텐츠 삭제 권한 확인 (작성자 또는 관리자만 가능)
    public static void requireDeletePermission(AppUser author, AppUser actor) {

        // 관리자가 아닌 경우 작성자 본인인지 추가 확인
        if (!"ADMIN".equals(actor.getRole())) requireAuthor(author, actor);
    }
}
