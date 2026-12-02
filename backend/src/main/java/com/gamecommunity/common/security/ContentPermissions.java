package com.gamecommunity.common.security;

import com.gamecommunity.common.exception.ResourceErrors;
import com.gamecommunity.member.entity.AppUser;

/** Access policy shared by posts and comments. */
public final class ContentPermissions {
    private ContentPermissions() {}

    public static void requireAuthor(AppUser author, AppUser actor) {
        if (!author.getId().equals(actor.getId())) throw ResourceErrors.forbidden();
    }

    public static void requireDeletePermission(AppUser author, AppUser actor) {
        if (!"ADMIN".equals(actor.getRole())) requireAuthor(author, actor);
    }
}
