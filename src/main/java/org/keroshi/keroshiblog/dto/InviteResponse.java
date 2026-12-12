package org.keroshi.keroshiblog.dto;

import org.keroshi.keroshiblog.domain.InviteCode;

import java.time.Instant;

public record InviteResponse(
	String code,
	boolean used,
	Instant createTime,
	Instant usedTime,
	String usedBy
) {
	public static InviteResponse from(InviteCode invite) {
		var user = invite.getUsedBy();
		return new InviteResponse(
				invite.getCode(),
				invite.isUsed(),
				invite.getCreateTime(),
				invite.getUsedTime(),
				user == null ? null : user.getUsername()
		);
	}
}
