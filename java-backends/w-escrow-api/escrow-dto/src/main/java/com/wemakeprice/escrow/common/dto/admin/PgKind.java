package com.wemakeprice.escrow.common.dto.admin;

import io.swagger.annotations.ApiModelProperty;

/**
 * Created by hoons on 2017. 3. 22..
 */
public enum PgKind {

    @ApiModelProperty(notes = "기본값 - 전체")
    NONE(0,"%"),
    @ApiModelProperty(notes = "엘지유플러스")
    LGU(1,"LGU"),
    @ApiModelProperty(notes = "KCP")
    KCP(2,"KCP"),
    @ApiModelProperty(notes = "이니시스")
    INICIS(3,"INICIS"),
    @ApiModelProperty(notes = "KICC")
    KICC(4,"KICC"),
    @ApiModelProperty(notes = "WONDER")
    WONDER(5,"WONDER"),
    ;

    int code;
    String pgName;

    PgKind(int code, String pgName){
        this.code = code;
        this.pgName = pgName;
    }

    public int getCode() {
        return code;
    }

    public String getPgName() {
        return pgName;
    }

    public static PgKind getPgKind(int code){
        for(PgKind pgKind : PgKind.values()){
            if(pgKind.code == code){
                return pgKind;
            }
        }
        return PgKind.NONE;
    }

    public static PgKind getPgKindName(String pgName){
        for(PgKind pgKind: PgKind.values()){
            if(pgKind.getPgName().equals(pgName)){
                return pgKind;
            }
        }
        return PgKind.NONE;
    }
}