package com.namchantran.carshop.entities;

import static com.querydsl.core.types.PathMetadataFactory.forVariable;
import com.querydsl.core.types.dsl.*;
import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.types.Path;

public class QHangSanXuat extends EntityPathBase<HangSanXuat> {

    public static final QHangSanXuat hangSanXuat = new QHangSanXuat("hangSanXuat");

    public final NumberPath<Long> id = createNumber("id", Long.class);
    public final StringPath tenHangSanXuat = createString("tenHangSanXuat");

    public QHangSanXuat(String variable) {
        super(HangSanXuat.class, forVariable(variable));
    }

    public QHangSanXuat(Path<? extends HangSanXuat> path) {
        super(path.getType(), path.getMetadata());
    }

    public QHangSanXuat(PathMetadata metadata) {
        super(HangSanXuat.class, metadata);
    }
}
