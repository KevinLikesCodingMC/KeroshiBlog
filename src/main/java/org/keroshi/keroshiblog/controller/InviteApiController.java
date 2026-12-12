package org.keroshi.keroshiblog.controller;

import org.keroshi.keroshiblog.dto.InviteResponse;
import org.keroshi.keroshiblog.result.Result;
import org.keroshi.keroshiblog.service.InviteCodeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/admin/api/invites")
public class InviteApiController {
	private final InviteCodeService inviteCodeService;

	public InviteApiController(InviteCodeService inviteCodeService) {
		this.inviteCodeService = inviteCodeService;
	}

	@GetMapping
	public Result<List<InviteResponse>> list() {
		return Result.ok(inviteCodeService.list().stream().map(InviteResponse :: from).toList());
	}

	@PostMapping
	public Result<Void> generate() {
		inviteCodeService.generate();
		return Result.ok();
	}
}
