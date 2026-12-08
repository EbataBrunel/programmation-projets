package com.group.save.services;

import com.group.save.dto.ChangePasswordRequest;
import com.group.save.dto.ForgotPasswordRequest;
import com.group.save.dto.PasswordRequestDto;
import com.group.save.dto.ResetPasswordRequest;

public interface PasswordResetService {
    public void forgotPassword(ForgotPasswordRequest request);
    public void resetPassword(ResetPasswordRequest request);
    public void changePassword(String username, ChangePasswordRequest request);
    public boolean existsPassword(PasswordRequestDto dto, Long userId);
}
