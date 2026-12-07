package com.Team9.physician.service;

import com.Team9.physician.dto.PhysicianPage;
import com.Team9.physician.dto.PhysicianSummary;
import java.util.List;
import com.Team9.physician.repository.PhysicianRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PhysicianService {
    private static final int PAGE_SIZE = 5;
    private final PhysicianRepository physicians;

    public PhysicianService(PhysicianRepository physicians) {
        this.physicians = physicians;
    }

    @Transactional(readOnly = true)
    public List<PhysicianSummary> listAll() {
        return physicians.listAll();
    }

    @Transactional(readOnly = true)
    public PhysicianPage list(int page) {
        long total = physicians.count();
        long pages = (total + PAGE_SIZE - 1) / PAGE_SIZE;
        long offset = (long) (page - 1) * PAGE_SIZE;
        return new PhysicianPage(physicians.list(PAGE_SIZE, offset), page, PAGE_SIZE,
                total, pages, page > 1, page < pages);
    }
}
