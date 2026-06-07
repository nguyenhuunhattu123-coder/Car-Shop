package com.namchantran.carshop.entities;

import static com.querydsl.core.types.PathMetadataFactory.forVariable;
import com.querydsl.core.types.dsl.*;
import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.types.Path;

public class QChiMucGioHang extends EntityPathBase<ChiMucGioHang> {

    public static final QChiMucGioHang chiMucGioHang = new QChiMucGioHang("chiMucGioHang");

    public final NumberPath<Long> id = createNumber("id", Long.class);
    public final NumberPath<Integer> so_luong = createNumber("so_luong", Integer.class);

    public QChiMucGioHang(String variable) {
        super(ChiMucGioHang.class, forVariable(variable));
    }

    public QChiMucGioHang(Path<? extends ChiMucGioHang> path) {
        super(path.getType(), path.getMetadata());
    }

    public QChiMucGioHang(PathMetadata metadata) {
        super(ChiMucGioHang.class, metadata);
    }
}
