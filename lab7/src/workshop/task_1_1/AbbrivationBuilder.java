package workshop.task_1_1;

import java.util.List;
import java.util.Objects;

/**
 * Created by olenasyrota on 6/28/16.
 */
public class AbbrivationBuilder {

    public static String build(List<String> list) {
        if (list == null) {
            return "";
        }
        return list.stream()
                .filter(Objects::nonNull)
                .filter(s -> !s.isEmpty())
                .map(s -> s.charAt(0))
                .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
                .toString();
    }
}
