package com.ks.batch.app.ksbatchapp.domain.mapper;

import com.ks.batch.app.ksbatchapp.domain.entity.SampleItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SampleItemMapper {
    int insert(SampleItem item);
}
