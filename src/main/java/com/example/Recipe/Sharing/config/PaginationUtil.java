package com.example.Recipe.Sharing.config;

import java.util.List;
import java.util.function.BiFunction;
import org.springframework.ui.Model;

public class PaginationUtil {

    public static <T> List<T> paginate(
            Model model,
            String listAttributeName,
            int requestedPage,
            int show,
            int totalRows,
            BiFunction<Integer, Integer, List<T>> queryFunction) {

        int pageCount = (int) Math.ceil((double) totalRows / show);
        if (pageCount < 1) {
            pageCount = 1;
        }

        int currentPage = Math.max(1, Math.min(requestedPage, pageCount));
        int offset = (currentPage - 1) * show;

        List<T> items = queryFunction.apply(show, offset);
        model.addAttribute(listAttributeName, items);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("pageCount", pageCount);

        return items;
    }
}