package com.namchantran.carshop.entities;

import static com.querydsl.core.types.PathMetadataFactory.forVariable;
import com.querydsl.core.types.dsl.*;
import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.types.Path;

public class QGioHang extends EntityPathBase<GioHang> {

    public static final QGioHang gioHang = new QGioHang("gioHang");

    public final NumberPath<Long> id = createNumber("id", Long.class);
    public final StringPath tong_tien = createString("tong_tien");

    public QGioHang(String variable) {
        super(GioHang.class, forVariable(variable));
    }

    public QGioHang(Path<? extends GioHang> path) {
        super(path.getType(), path.getMetadata());
    }

    public QGioHang(PathMetadata metadata) {
        super(GioHang.class, metadata);
    }
}
