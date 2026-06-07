package com.namchantran.carshop.entities;

import static com.querydsl.core.types.PathMetadataFactory.forVariable;
import com.querydsl.core.types.dsl.*;
import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.types.Path;

public class QDanhMuc extends EntityPathBase<DanhMuc> {

    public static final QDanhMuc danhMuc = new QDanhMuc("danhMuc");

    public final NumberPath<Long> id = createNumber("id", Long.class);
    public final StringPath tenDanhMuc = createString("tenDanhMuc");

    public QDanhMuc(String variable) {
        super(DanhMuc.class, forVariable(variable));
    }

    public QDanhMuc(Path<? extends DanhMuc> path) {
        super(path.getType(), path.getMetadata());
    }

    public QDanhMuc(PathMetadata metadata) {
        super(DanhMuc.class, metadata);
    }
}
