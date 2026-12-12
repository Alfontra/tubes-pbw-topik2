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

        // 1. Hitung total halaman (minimal 1)
        int pageCount = (int) Math.ceil((double) totalRows / show);
        if (pageCount < 1) {
            pageCount = 1;
        }

        // 2. Pastikan nomor halaman valid (tidak < 1 dan tidak > pageCount)
        int currentPage = Math.max(1, Math.min(requestedPage, pageCount));

        // 3. Hitung posisi offset untuk SQL
        int offset = (currentPage - 1) * show;

        // 4. Jalankan query pengambilan data per halaman (limit = show, offset = offset)
        List<T> items = queryFunction.apply(show, offset);

        // 5. Otomatis kirim semua variabel yang dibutuhkan Thymeleaf ke Model
        model.addAttribute(listAttributeName, items);
        model.addAttribute("currentPage", currentPage);
        model.addAttribute("pageCount", pageCount);

        return items;
    }
}