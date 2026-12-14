package com.example.demo.Pages.Products.Components;

import com.example.demo.Common.Common;
import com.example.demo.Common.CommonComponents;
import com.example.demo.DTOS.ComboBoxMaterial;
import com.example.demo.Enums.SpecTypes;
import com.example.demo.Services.CommonService.CommonService;
import com.example.demo.Services.Material.MaterialService;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import lombok.SneakyThrows;

import java.util.ArrayList;
import java.util.List;

public class MaterialAndDetails {


    CommonComponents commonComponents;
    Common common;
    MaterialService materialService;
    Grids grids;

    List<ComboBoxMaterial> materialNames = new ArrayList<>();


    @SneakyThrows
    public MaterialAndDetails(CommonComponents commonComponents, Common common,MaterialService materialService,Grids grids) {
        this.commonComponents = commonComponents;
        this.common = common;
        this.materialService = materialService;
        this.grids = grids;
        materialNames.addAll(materialService.getMaterialNames());
    }


    // components for extra details grid
    public TextField specName(String name){
        TextField textField = new TextField();
        textField.setValue(name);
        return textField;
    }

    public TextArea specDescription(String name){
        TextArea textArea = new TextArea();
        textArea.setValue(name);
        textArea.setWidthFull();
        return textArea;
    }

    public ComboBox<SpecTypes> specType(SpecTypes name){
        ComboBox<SpecTypes> textArea = new ComboBox();
        textArea.setItems(SpecTypes.values());
        textArea.setValue(name);
        textArea.setWidthFull();
        return textArea;
    }


}
