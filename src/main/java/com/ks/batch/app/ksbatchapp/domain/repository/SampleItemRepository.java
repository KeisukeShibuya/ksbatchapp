package com.ks.batch.app.ksbatchapp.domain.repository;

import com.ks.batch.app.ksbatchapp.domain.entity.SampleItem;
import com.ks.batch.app.ksbatchapp.domain.mapper.SampleItemMapper;
import org.springframework.stereotype.Repository;

@Repository
public class SampleItemRepository {

    private final SampleItemMapper mapper;

    public SampleItemRepository(SampleItemMapper mapper) {
        this.mapper = mapper;
    }

    public SampleItem save(String name) {
        SampleItem item = new SampleItem();
        item.setName(name);
        mapper.insert(item);
        return item;
    }
}
