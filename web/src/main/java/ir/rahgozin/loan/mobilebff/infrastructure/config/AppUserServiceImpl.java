package ir.rahgozin.loan.mobilebff.infrastructure.config;

import ir.rahgozin.common.tokenmanager.AppUser;
import ir.rahgozin.common.tokenmanager.AppUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AppUserServiceImpl implements AppUserService {

    AppUser appUser = null;

    @Override
    public Optional<AppUser> findAppUserByAZP(String s) {
        if (appUser == null) {
            appUser = new AppUser();
            appUser.setUserName("mobile");
        }
        return Optional.of(appUser);
    }
}
