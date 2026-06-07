package com.namchantran.carshop.entities;

import static com.querydsl.core.types.PathMetadataFactory.forVariable;
import com.querydsl.core.types.dsl.*;
import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.types.Path;

public class QLienHe extends EntityPathBase<LienHe> {

    public static final QLienHe lienHe = new QLienHe("lienHe");

    public final NumberPath<Long> id = createNumber("id", Long.class);
    public final StringPath emailLienHe = createString("emailLienHe");
    public final StringPath noiDungLienHe = createString("noiDungLienHe");
    public final StringPath noiDungTraLoi = createString("noiDungTraLoi");
    public final DateTimePath<java.util.Date> ngayLienHe = createDateTime("ngayLienHe", java.util.Date.class);
    public final DateTimePath<java.util.Date> ngayTraLoi = createDateTime("ngayTraLoi", java.util.Date.class);
    public final StringPath trangThai = createString("trangThai");

    public QLienHe(String variable) {
        super(LienHe.class, forVariable(variable));
    }

    public QLienHe(Path<? extends LienHe> path) {
        super(path.getType(), path.getMetadata());
    }

    public QLienHe(PathMetadata metadata) {
        super(LienHe.class, metadata);
    }
}
