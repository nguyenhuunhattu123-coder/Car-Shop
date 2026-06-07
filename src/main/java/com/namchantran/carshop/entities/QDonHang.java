package com.namchantran.carshop.entities;

import static com.querydsl.core.types.PathMetadataFactory.forVariable;
import com.querydsl.core.types.dsl.*;
import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.types.Path;

public class QDonHang extends EntityPathBase<DonHang> {

    public static final QDonHang donHang = new QDonHang("donHang");

    public final NumberPath<Long> id = createNumber("id", Long.class);
    public final StringPath diaChiNhan = createString("diaChiNhan");
    public final StringPath sdtNhanHang = createString("sdtNhanHang");
    public final StringPath hoTenNguoiNhan = createString("hoTenNguoiNhan");
    public final DateTimePath<java.util.Date> ngayDatHang = createDateTime("ngayDatHang", java.util.Date.class);
    public final DateTimePath<java.util.Date> ngayGiaoHang = createDateTime("ngayGiaoHang", java.util.Date.class);
    public final DateTimePath<java.util.Date> ngayNhanHang = createDateTime("ngayNhanHang", java.util.Date.class);
    public final StringPath trangThaiDonHang = createString("trangThaiDonHang");
    public final StringPath ghiChu = createString("ghiChu");
    public final NumberPath<Long> tongGiaTri = createNumber("tongGiaTri", Long.class);

    public QDonHang(String variable) {
        super(DonHang.class, forVariable(variable));
    }

    public QDonHang(Path<? extends DonHang> path) {
        super(path.getType(), path.getMetadata());
    }

    public QDonHang(PathMetadata metadata) {
        super(DonHang.class, metadata);
    }
}
