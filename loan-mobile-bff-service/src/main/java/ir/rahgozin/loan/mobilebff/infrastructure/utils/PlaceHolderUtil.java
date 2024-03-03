package ir.rahgozin.loan.mobilebff.infrastructure.utils;


import com.hubspot.jinjava.Jinjava;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PlaceHolderUtil {
    Jinjava jinjava = new Jinjava();

    public String render(String text, Map<String, Object> context) {
        return jinjava.render(text, context);
    }

}
