package com.wemakeprice.review.dto.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.annotations.ApiModelProperty;

/**
 * Created by jwlee on 2016. 5. 18..
 */
public class Sample {
    private String name;
    private String id;


    public Sample(String id, String name) {
        this.id = id;
        this.name = name;
    }


    @JsonProperty(required = false)
    @ApiModelProperty(notes = "The id of the user", required = false)
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @JsonProperty(required = false)
    @ApiModelProperty(notes = "The name of the user", required = false)
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
