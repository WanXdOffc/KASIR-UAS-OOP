package guibyme.controller;

import guibyme.dao.PemasukanDAO;
import guibyme.model.Pemasukan;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller untuk logika bisnis pemasukan.
 */
public class PemasukanController {

    private final PemasukanDAO pemasukanDAO;

    public PemasukanController(PemasukanDAO pemasukanDAO) {
        this.pemasukanDAO = pemasukanDAO;
    }

    public List<Pemasukan> loadAll() {
        return pemasukanDAO.findAll();
    }

    public boolean save(Pemasukan pemasukan) {
        return pemasukanDAO.save(pemasukan);
    }

    public boolean update(Pemasukan pemasukan) {
        return pemasukanDAO.update(pemasukan);
    }

    public boolean delete(int id) {
        return pemasukanDAO.delete(id);
    }

    /**
     * Cari pemasukan berdasarkan keyword.
     * Cocokkan ke: tanggal, deskripsi.
     */
    public List<Pemasukan> search(String keyword) {
        String kw = keyword.toLowerCase();
        return pemasukanDAO.findAll().stream()
                .filter(p ->
                    String.valueOf(p.getTanggal()).contains(kw)
                    || (p.getDeskripsi() != null && p.getDeskripsi().toLowerCase().contains(kw))
                )
                .collect(Collectors.toList());
    }
}
