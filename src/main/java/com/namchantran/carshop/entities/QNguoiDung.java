package com.namchantran.carshop.entities;

import static com.querydsl.core.types.PathMetadataFactory.forVariable;
import com.querydsl.core.types.dsl.*;
import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.types.Path;

public class QNguoiDung extends EntityPathBase<NguoiDung> {

    public static final QNguoiDung nguoiDung = new QNguoiDung("nguoiDung");

    public final NumberPath<Long> id = createNumber("id", Long.class);
    public final StringPath email = createString("email");
    public final StringPath hoTen = createString("hoTen");
    public final StringPath soDienThoai = createString("soDienThoai");
    public final StringPath diaChi = createString("diaChi");
    public final StringPath password = createString("password");

    public QNguoiDung(String variable) {
        super(NguoiDung.class, forVariable(variable));
    }

    public QNguoiDung(Path<? extends NguoiDung> path) {
        super(path.getType(), path.getMetadata());
    }

    public QNguoiDung(PathMetadata metadata) {
        super(NguoiDung.class, metadata);
    }
}
