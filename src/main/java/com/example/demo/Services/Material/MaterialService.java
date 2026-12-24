package com.example.demo.Services.Material;

import com.example.demo.Common.Logic.HttpCallLogic;
import com.example.demo.Common.Logic.Material.MaterialDeactivateConfirmation;
import com.example.demo.DTOS.ComboBoxMaterial;
import com.example.demo.DTOS.Common.GraphDataDateValue;
import com.example.demo.DTOS.Common.GraphDataStringValue;
import com.example.demo.DTOS.Common.MiniStatHolder;
import com.example.demo.DTOS.Material.MaterialConfirmationToRemove;
import com.example.demo.Entity.Materials;
import com.example.demo.DTOS.DashBoard.DashBoardMaterialStock;
import com.example.demo.DTOS.DashBoard.DashBoardMaterialUsageInfo;
import com.example.demo.DTOS.DashBoard.MaterialLowNo;
import com.example.demo.DTOS.Error.ErrorResponse;
import com.example.demo.Enums.PriceGraphType;
import com.example.demo.FilterDTO.Material.MaterialViewOnProductUsageFilter;
import com.example.demo.DTOS.Material.MaterialBriefDto;
import com.example.demo.FilterDTO.Material.MaterialFilterHolder;
import com.example.demo.DTOS.Material.MaterialInfo;
import com.example.demo.DTOS.StockMovement.StockMovementGrid;
import com.example.demo.DTOS.RelatedProducts;
import com.example.demo.Pages.Reports.Common.ReportMiniStatHolder;
import com.example.demo.Pages.Reports.ReportsPages.MaterialReport.DTO.MaterialLowStockGrid;
import com.example.demo.Pages.Reports.ReportsPages.MaterialReport.DTO.MaterialReportPieChart;
import lombok.Setter;
import lombok.SneakyThrows;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

@Service
@Setter
public class MaterialService {

    HttpCallLogic httpCallLogic;
    Consumer<Boolean> success;
    MaterialDeactivateConfirmation materialConfirmationToRemove;

    public MaterialService(HttpCallLogic httpCallLogic, MaterialDeactivateConfirmation materialConfirmationToRemove) {
        this.httpCallLogic = httpCallLogic;
        this.materialConfirmationToRemove = materialConfirmationToRemove;
    }

    @SneakyThrows
    public List<ComboBoxMaterial> getMaterialNames() {

        return Arrays.stream(httpCallLogic.HttpCall("material/getMaterialNames", HttpMethod.GET,null, ComboBoxMaterial[].class,false)).toList();

    }


    public List<MaterialBriefDto> getUserMaterialsList(MaterialFilterHolder materialFilterHolder,String jwt) {

        return Arrays.stream(httpCallLogic.HttpCallWithJwt("material/getAllMaterialForFeed", HttpMethod.POST,materialFilterHolder, MaterialBriefDto[].class,false,jwt)).toList();

    }

    @SneakyThrows
    public Long getPageCount(MaterialFilterHolder materialFilterHolder) {

        return httpCallLogic.HttpCall("material/getTotalPages", HttpMethod.POST,materialFilterHolder, Long.class,false);

    }

    @SneakyThrows
    public void updateMaterialStock(Long materialId, Long newStock) {

        httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("quickMaterialActions/updateMaterialStock", HttpMethod.GET,String.format("%d/%d",materialId,newStock), ErrorResponse.class,true),"Materials",success,true);

    }

    @SneakyThrows
    public void updateMaterialDeliveryDate(Long materialId, LocalDate newDelivery) {

        httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("quickMaterialActions/updateMaterialDeliveryDate", HttpMethod.GET,String.format("%d/%s",materialId,newDelivery), ErrorResponse.class,true),"Materials",success,true);

    }


    // ======================================================
    // related prodcuts for the material main page quick action product view
    //==========================================================
    @SneakyThrows

    public List<RelatedProducts> getRelatedProductsAccordingToMaterial(MaterialViewOnProductUsageFilter filterData) {

        return Arrays.stream(httpCallLogic.HttpCall("material/getRelatedProductsAccordingToMaterial", HttpMethod.POST,filterData, RelatedProducts[].class,false)).toList();

    }


    // ======================================================
    // related prodcuts for the material main page quick action product view
    //==========================================================
    @SneakyThrows
    public List<StockMovementGrid> getMaterialMovementQuickAction(Long id, LocalDate fromDate, LocalDate toDate , String jwt, Long page) {

        if(jwt == null){
            return Arrays.stream(httpCallLogic.HttpCall("stockMovement/getAllStockMovement", HttpMethod.GET,String.format("%d/%s/%s/%d",id,fromDate,toDate,page), StockMovementGrid[].class,true)).toList();

        }
        else{
            return Arrays.stream(httpCallLogic.HttpCallWithJwt("stockMovement/getAllStockMovement", HttpMethod.GET,String.format("%d/%s/%s/%d",id,fromDate,toDate,page), StockMovementGrid[].class,true,jwt)).toList();

        }


    }

    @SneakyThrows
    public Long getAllStockMovementGetPages(Long id, LocalDate fromDate, LocalDate toDate , String jwt) {

        if(jwt == null){
            return httpCallLogic.HttpCall("stockMovement/getAllStockMovementGetPages", HttpMethod.GET,String.format("%d/%s/%s",id,fromDate,toDate), Long.class,true);

        }
        else{
            return httpCallLogic.HttpCallWithJwt("stockMovement/getAllStockMovementGetPages", HttpMethod.GET,String.format("%d/%s/%s",id,fromDate,toDate), Long.class,true,jwt);

        }


    }


    @SneakyThrows

    public Long getRelatedProductsPages(MaterialViewOnProductUsageFilter filterData) {

        return httpCallLogic.HttpCall("material/getRelatedProductsPages", HttpMethod.POST,filterData, Long.class,false);

    }




    @SneakyThrows
    public MiniStatHolder getMiniStats(LocalDate fromDate, LocalDate toDate) {

        return httpCallLogic.HttpCall("material/getMaterialMiniStats", HttpMethod.GET,String.format("%s/%s",fromDate,toDate), MiniStatHolder.class,true);

    }


    @SneakyThrows
    public void saveNewMaterial(Materials mat) {

        httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("material/createNewMaterial", HttpMethod.POST, mat, ErrorResponse.class,false),"Materials",success,true);

    }

    @SneakyThrows
    public void removeProduct(Long id) {

        Object answer = null;

        try {

            answer = httpCallLogic.HttpCall("material/deleteMaterial", HttpMethod.GET, id, ErrorResponse.class, true);

            httpCallLogic.checkResponse((ErrorResponse) answer, null, success, true);
        }
        catch (Exception e){

            answer = httpCallLogic.HttpCall("material/deleteMaterial", HttpMethod.GET, id, MaterialConfirmationToRemove.class, true);

            materialConfirmationToRemove.confirmMaterialDeactivation((MaterialConfirmationToRemove) answer);
        }
    }

    @SneakyThrows
    public Materials getMaterial(Long id) {
               return  httpCallLogic.HttpCall("material/getMaterial", HttpMethod.GET, id, Materials.class,true);

    }


    @SneakyThrows
    public void editProduct(Materials mat) {
        httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("material/editExistingMaterial", HttpMethod.POST, mat, ErrorResponse.class,false),"Materials",success,true);
    }

    // report page


    @SneakyThrows
    public ReportMiniStatHolder getProductMiniStatData(LocalDate fromDate, LocalDate toDate, String jwt) {

        return httpCallLogic.HttpCallWithJwt("material/getMaterialMiniStatData", HttpMethod.GET,String.format("%s/%s",fromDate,toDate), ReportMiniStatHolder.class,true,jwt);

    }

    @SneakyThrows
    public MaterialReportPieChart getReportPagePieChart(LocalDate fromDate, LocalDate toDate, String jwt) {

        return httpCallLogic.HttpCallWithJwt("material/getMaterialByStatus", HttpMethod.GET,String.format("%s/%s",fromDate,toDate), MaterialReportPieChart.class,true,jwt);

    }

    @SneakyThrows
    public List<GraphDataDateValue> getReportPageLineChart(LocalDate fromDate, LocalDate toDate, String jwt) {

        return Arrays.stream(httpCallLogic.HttpCallWithJwt("material/getMaterialByLineChart", HttpMethod.GET,String.format("%s/%s",fromDate,toDate), GraphDataDateValue[].class,true,jwt)).toList();

    }

    @SneakyThrows
    public List<MaterialLowStockGrid> getLowMaterialGrid(LocalDate fromDate, LocalDate toDate, String jwt) {

        return Arrays.stream(httpCallLogic.HttpCallWithJwt("material/getMaterialLowStock", HttpMethod.GET,String.format("%s/%s",fromDate,toDate), MaterialLowStockGrid[].class,true,jwt)).toList();

    }

    @SneakyThrows
    public List<StockMovementGrid> getMaterialMovement(LocalDate fromDate, LocalDate toDate, String jwt) {

        return Arrays.stream(httpCallLogic.HttpCallWithJwt("material/getMaterialMovement", HttpMethod.GET,String.format("%s/%s",fromDate,toDate), StockMovementGrid[].class,true,jwt)).toList();

    }

    @SneakyThrows
    public List<MaterialInfo> getAllAvailableMaterials(String prompt) {

        return Arrays.stream(httpCallLogic.HttpCall("material/getAllAvailableMaterials", HttpMethod.GET,prompt, MaterialInfo[].class,true)).toList();

    }




    @SneakyThrows
    public List<MaterialInfo> getAllAvailableMaterialsJWT(String prompt, String jwt) {

        return Arrays.stream(httpCallLogic.HttpCallWithJwt("material/getAllAvailableMaterials", HttpMethod.GET,prompt, MaterialInfo[].class,true,jwt)).toList();

    }

    @SneakyThrows
    public MaterialInfo getMaterialInfoAccordingToId(Long id, Long productId) {

        if(productId == null){
            productId = -99L;
        }

        return httpCallLogic.HttpCall("material/getMaterialInfoAccordingToId", HttpMethod.GET,String.format("%d/%d",id,productId), MaterialInfo.class,true);

    }

    @SneakyThrows
    public Materials getMaterialAccordingToId(Long id) {



        return httpCallLogic.HttpCall("material/getMaterialAccordingToId", HttpMethod.GET,id, Materials.class,true);

    }

    // dashboard

    @SneakyThrows
    public DashBoardMaterialStock getDashBoardMiniStatas(LocalDate from, LocalDate to) {

        return httpCallLogic.HttpCall("material/getDashBoardMiniStatas", HttpMethod.GET,String.format("%s/%s",from,to), DashBoardMaterialStock.class,true);

    }

    @SneakyThrows
    public DashBoardMaterialUsageInfo getMiniDashboardTwoMoreIndepth(LocalDate from, LocalDate to) {

        return httpCallLogic.HttpCall("material/getMiniDashboardTwoMoreIndepth", HttpMethod.GET,String.format("%s/%s",from,to), DashBoardMaterialUsageInfo.class,true);

    }


    @SneakyThrows
    public List<MaterialLowNo> getMaterialLowNoStock() {

        return Arrays.stream(httpCallLogic.HttpCall("material/getMaterialLowNoStock", HttpMethod.GET,null, MaterialLowNo[].class,false)).toList();

    }

    @SneakyThrows
    public List<GraphDataStringValue> getMaterialPriceTrackerInfo(PriceGraphType priceGraphType,Long materialId){
        return Arrays.stream(httpCallLogic.HttpCall("material/getMaterialPriceTrackerInfo", HttpMethod.GET, String.format("%s/%d",priceGraphType,materialId) , GraphDataStringValue[].class,true)).toList();
    }








}
