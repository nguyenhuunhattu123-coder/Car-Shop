package com.namchantran.carshop.entities;

import static com.querydsl.core.types.PathMetadataFactory.forVariable;
import com.querydsl.core.types.dsl.*;
import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.types.Path;

public class QSanPham extends EntityPathBase<SanPham> {

    public static final QSanPham sanPham = new QSanPham("sanPham");

    public final NumberPath<Long> id = createNumber("id", Long.class);
    public final StringPath tenSanPham = createString("tenSanPham");
    public final NumberPath<Long> donGia = createNumber("donGia", Long.class);
    public final NumberPath<Integer> donViKho = createNumber("donViKho", Integer.class);
    public final NumberPath<Integer> donViBan = createNumber("donViBan", Integer.class);
    public final StringPath thongTinBaoHanh = createString("thongTinBaoHanh");
    public final StringPath thongTinChung = createString("thongTinChung");
    public final StringPath xuatSu = createString("xuatSu");
    public final StringPath kieuDang = createString("kieuDang");
    public final StringPath hopSo = createString("hopSo");
    public final StringPath soKM = createString("soKM");
    public final StringPath mauXe = createString("mauXe");
    public final StringPath soChoNgoi = createString("soChoNgoi");

    public QSanPham(String variable) {
        super(SanPham.class, forVariable(variable));
    }

    public QSanPham(Path<? extends SanPham> path) {
        super(path.getType(), path.getMetadata());
    }

    public QSanPham(PathMetadata metadata) {
        super(SanPham.class, metadata);
    }
}
