package com.namchantran.carshop.entities;

import static com.querydsl.core.types.PathMetadataFactory.forVariable;
import com.querydsl.core.types.dsl.*;
import com.querydsl.core.types.PathMetadata;
import com.querydsl.core.types.Path;

public class QVaiTro extends EntityPathBase<VaiTro> {

    public static final QVaiTro vaiTro = new QVaiTro("vaiTro");

    public final NumberPath<Long> id = createNumber("id", Long.class);
    public final StringPath tenVaiTro = createString("tenVaiTro");

    public QVaiTro(String variable) {
        super(VaiTro.class, forVariable(variable));
    }

    public QVaiTro(Path<? extends VaiTro> path) {
        super(path.getType(), path.getMetadata());
    }

    public QVaiTro(PathMetadata metadata) {
        super(VaiTro.class, metadata);
    }
}
