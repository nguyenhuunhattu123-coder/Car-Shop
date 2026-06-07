package com.namchantran.carshop.entities;

import static com.querydsl.core.types.PathMetadataFactory.forVariable;
import com.querydsl.core.types.dsl.*;
import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.types.Path;

public class QChiTietDonHang extends EntityPathBase<ChiTietDonHang> {

    public static final QChiTietDonHang chiTietDonHang = new QChiTietDonHang("chiTietDonHang");

    public final NumberPath<Long> id = createNumber("id", Long.class);
    public final NumberPath<Long> donGia = createNumber("donGia", Long.class);
    public final NumberPath<Integer> soLuongDat = createNumber("soLuongDat", Integer.class);
    public final NumberPath<Integer> soLuongNhanHang = createNumber("soLuongNhanHang", Integer.class);

    public QChiTietDonHang(String variable) {
        super(ChiTietDonHang.class, forVariable(variable));
    }

    public QChiTietDonHang(Path<? extends ChiTietDonHang> path) {
        super(path.getType(), path.getMetadata());
    }

    public QChiTietDonHang(PathMetadata metadata) {
        super(ChiTietDonHang.class, metadata);
    }
}
