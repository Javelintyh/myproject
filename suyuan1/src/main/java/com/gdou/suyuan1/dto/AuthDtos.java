package com.gdou.suyuan1.dto;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "AuthDtos", description = "认证相关请求模型")
public class AuthDtos {
    @Schema(name = "LoginRequest", description = "登录请求")
    public static class LoginRequest {
        @NotBlank
        @Schema(description = "登录编码", example = "NODE1001")
        private String code;
        @NotBlank
        @Schema(description = "登录密码", example = "123456")
        private String password;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    @Schema(name = "UpdatePasswordRequest", description = "修改密码请求")
    public static class UpdatePasswordRequest {
        @NotBlank
        @Schema(description = "原密码", example = "123456")
        private String oldPassword;
        @NotBlank
        @Schema(description = "新密码", example = "Abc@2025")
        private String newPassword;

        public String getOldPassword() {
            return oldPassword;
        }

        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }

        public String getNewPassword() {
            return newPassword;
        }

        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
}

