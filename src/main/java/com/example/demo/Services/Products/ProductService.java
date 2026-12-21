package com.example.demo.Services.Products;

import com.example.demo.Common.Logic.HttpCallLogic;
import com.example.demo.DTOS.Client.AddNewReviewProduct;
import com.example.demo.DTOS.Client.CategoryDisplay;
import com.example.demo.DTOS.Client.ClientCategorys;
import com.example.demo.DTOS.Client.ProductsClients;
import com.example.demo.DTOS.Common.GraphDataLongValue;
import com.example.demo.DTOS.Common.GraphDataStringValue;
import com.example.demo.DTOS.Common.MiniStatHolder;
import com.example.demo.DTOS.Error.ErrorResponse;
import com.example.demo.Entity.CustomProduct;
import com.example.demo.Entity.Product;
import com.example.demo.Entity.ProductJoin.UserFavoriteProducts;
import com.example.demo.Enums.Category;
import com.example.demo.Enums.PriceGraphType;
import com.example.demo.FilterDTO.Client.ClientProductsFilter;
import com.example.demo.FilterDTO.Prodcut.ProductFilterHolder;
import com.example.demo.DTOS.Orders.OrderAddProducts;
import com.example.demo.DTOS.Products.ProductFeedModel;

import com.example.demo.Pages.Reports.Common.ReportMiniStatHolder;
import com.example.demo.Pages.Reports.ReportsPages.ProductReportpPage.DTO.ProductLowStockList;
import com.example.demo.Pages.Reports.ReportsPages.ProductReportpPage.DTO.ProductPerformanceReport;
import com.example.demo.Pages.Reports.ReportsPages.ProductReportpPage.DTO.ProductReportPieChart;
import lombok.Setter;
import lombok.SneakyThrows;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

@Service
@Setter
public class ProductService {


    HttpCallLogic httpCallLogic;
    Consumer<Boolean> success;
    Consumer<Boolean> reviewSuccess;

    public ProductService(HttpCallLogic httpCallLogic) {
        this.httpCallLogic = httpCallLogic;
    }

    // good for specific data need
    @SneakyThrows
    public List<ProductFeedModel> loadProductFeedModel(ProductFilterHolder productFilterHolder, String jwt) {
        return Arrays.stream(
                httpCallLogic.HttpCallWithJwt("product/getProducts", HttpMethod.POST,productFilterHolder, ProductFeedModel[].class,false,jwt)).toList();
    }

    @SneakyThrows
    public Long loadProductPageCount(ProductFilterHolder productFilterHolder){
        return httpCallLogic.HttpCall("product/getPages", HttpMethod.POST,productFilterHolder, Long.class,false);
    }


    @SneakyThrows
    public void removeProductById(Long id){
         httpCallLogic.checkResponse(
                 httpCallLogic.HttpCall("product/removeProduct", HttpMethod.POST, id, ErrorResponse.class,false),"Products/1",success,true);
    }


    @SneakyThrows
    public void saveMultipleProducts(Product product){
        httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("product/addNewMultipleProduct", HttpMethod.POST, product, ErrorResponse.class,false),null,success,true);
    }


    @SneakyThrows
    public void saveEditedMultipleProduct(Product product){
        httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("product/saveEditedMultipleProduct", HttpMethod.POST, product, ErrorResponse.class,false),null,success,true);
    }


    @SneakyThrows
    public List<OrderAddProducts> getProductsForAddOrder(){
        return Arrays.stream(httpCallLogic.HttpCall("product/getProductsForAddOrder", HttpMethod.GET, null, OrderAddProducts[].class,false)).toList();
    }


    @SneakyThrows
    public List<Product> getAllProductsAccordingToTheUser(){
        return Arrays.stream(httpCallLogic.HttpCall("product/getAllProductsAccordingToTheUser", HttpMethod.GET, "All", Product[].class,true)).toList();
    }

    @SneakyThrows
    public List<Product> getAllProductsAccordingToTheUserJWT(String prompt,String jwt){
        return Arrays.stream(httpCallLogic.HttpCallWithJwt("product/getAllProductsAccordingToTheUser", HttpMethod.GET, prompt, Product[].class,true,jwt)).toList();
    }



    @SneakyThrows
    public List<CustomProduct> getAllCustomProductsAccordingToTheUser(){
        return Arrays.stream(httpCallLogic.HttpCall("product/getAllCustomProductsAccordingToTheUser", HttpMethod.GET, null, CustomProduct[].class,false)).toList();
    }


    @SneakyThrows
    public List<OrderAddProducts> getExisitingData(Long id){
        return Arrays.stream(httpCallLogic.HttpCall("product/getExistingData", HttpMethod.GET, id, OrderAddProducts[].class,true)).toList();
    }


    @SneakyThrows
    public MiniStatHolder getMiniStats(LocalDate from, LocalDate to){
        return httpCallLogic.HttpCall("product/getProductMiniStats", HttpMethod.GET, String.format("%s/%s",from,to), MiniStatHolder.class,true);
    }

    @SneakyThrows
    public Product getProduct(Long id){
        return httpCallLogic.HttpCall("product/getProduct", HttpMethod.GET, id, Product.class,true);
    }



    // report calls

    @SneakyThrows
    public ReportMiniStatHolder getMiniStatsProduct(LocalDate from, LocalDate to, String jwt){
        return httpCallLogic.HttpCallWithJwt("product/getMiniStats", HttpMethod.GET, String.format("%s/%s",from,to), ReportMiniStatHolder.class,true,jwt);
    }

    @SneakyThrows
    public List<GraphDataLongValue> getTopProducts(LocalDate from, LocalDate to,int amountOfData, String jwt){
        return Arrays.stream(httpCallLogic.HttpCallWithJwt("product/getTopProducts", HttpMethod.GET, String.format("%s/%s/%d",from,to,amountOfData), GraphDataLongValue[].class,true,jwt)).toList();
    }

    @SneakyThrows
    public List<ProductReportPieChart> getPieChartProductReport(LocalDate from, LocalDate to, String jwt){
        return Arrays.stream(httpCallLogic.HttpCallWithJwt("product/getPieChartProductReport", HttpMethod.GET, String.format("%s/%s",from,to), ProductReportPieChart[].class,true,jwt)).toList();
    }

    @SneakyThrows
    public List<ProductLowStockList> getLowStockAlerts(LocalDate from, LocalDate to, String jwt){
        return Arrays.stream(httpCallLogic.HttpCallWithJwt("product/getLowStockAlerts", HttpMethod.GET, String.format("%s/%s",from,to), ProductLowStockList[].class,true,jwt)).toList();
    }

    @SneakyThrows
    public List<ProductPerformanceReport> getProductPerformance(LocalDate from, LocalDate to, String jwt){
        return Arrays.stream(httpCallLogic.HttpCallWithJwt("product/getProductPerformance", HttpMethod.GET, String.format("%s/%s",from,to), ProductPerformanceReport[].class,true,jwt)).toList();
    }


    // ====================================================================
    // Client side category
    // ====================================================================

    @SneakyThrows
    public List<CategoryDisplay> getClientProductCategorys(int amountOfCategorys){
        return Arrays.stream(httpCallLogic.HttpCall("product/getClientProductCategorys", HttpMethod.GET, amountOfCategorys , CategoryDisplay[].class,true)).toList();
    }

    @SneakyThrows
    public List<ProductsClients> getProductsClients(int amountOfItems){
        return Arrays.stream(httpCallLogic.HttpCall("product/getProductsClients", HttpMethod.GET, amountOfItems , ProductsClients[].class,true)).toList();
    }

    @SneakyThrows
    public List<ProductsClients> getSimilarItems(Category category, Long ignore){
        return Arrays.stream(httpCallLogic.HttpCall("product/getSimilarItems", HttpMethod.GET, String.format("%s/%d",category,ignore) , ProductsClients[].class,true)).toList();
    }

    @SneakyThrows
    public List<ClientCategorys> getClientCategorysWithCount(){
        return Arrays.stream(httpCallLogic.HttpCall("product/getClientCategorysWithCount", HttpMethod.GET, null , ClientCategorys[].class,false)).toList();
    }


    @SneakyThrows
    public List<String> findAllAvailableMaterialNames(){
        return Arrays.stream(httpCallLogic.HttpCall("product/findAllAvailableMaterialNames", HttpMethod.GET, null , String[].class,false)).toList();
    }

    @SneakyThrows
    public List<String> findAllAvailableColors(){
        return Arrays.stream(httpCallLogic.HttpCall("product/findAllAvailableColors", HttpMethod.GET, null , String[].class,false)).toList();
    }


    @SneakyThrows
    public List<ProductsClients> getProductsAccordingToFilter(ClientProductsFilter filter, String jwt){
        return Arrays.stream(httpCallLogic.HttpCallWithJwt("product/getProductsAccordingToFilter", HttpMethod.POST, filter , ProductsClients[].class,false,jwt)).toList();
    }
    @SneakyThrows
    public List<ProductsClients> getProductsAccordingToFilterNonJWT(ClientProductsFilter filter){
        return Arrays.stream(httpCallLogic.HttpCall("product/getProductsAccordingToFilter", HttpMethod.POST, filter , ProductsClients[].class,false)).toList();
    }

    @SneakyThrows
    public List<ProductsClients> getProductsAccordingToFilterNonJWTRandom(ClientProductsFilter filter){
        return Arrays.stream(httpCallLogic.HttpCall("product/getProductsAccordingToFilterRandom", HttpMethod.POST, filter , ProductsClients[].class,false)).toList();
    }

    @SneakyThrows
    public List<ProductsClients> getWhiteListedProducts(ClientProductsFilter filter){
        return Arrays.stream(httpCallLogic.HttpCall("product/getWhiteListedProducts", HttpMethod.POST, filter , ProductsClients[].class,false)).toList();
    }



    @SneakyThrows
    public void removeMultivariantProduct(Long id){
        httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("product/removeMultivariantProduct", HttpMethod.GET, id, ErrorResponse.class,true),"Products",success,true);
    }

    @SneakyThrows
    public void addNewReview(AddNewReviewProduct productComments){
        httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("product/addNewReview", HttpMethod.POST, productComments, ErrorResponse.class,false),null,success,true);
    }

    @SneakyThrows
    public List<UserFavoriteProducts> getUserFavoriteProducts(){
        return Arrays.stream(httpCallLogic.HttpCall("product/getUserFavoriteProducts", HttpMethod.GET, null , UserFavoriteProducts[].class,false)).toList();
    }

    @SneakyThrows
    public void addProductToFavorites(Long id){
         httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("product/addProductToFavorites", HttpMethod.GET, id , ErrorResponse.class,true),null,success,true);
    }

    @SneakyThrows
    public void removeProductToFavorites(Long id){
        httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("product/removeProductToFavorites", HttpMethod.GET, id , ErrorResponse.class,true),null,success,true);
    }

    @SneakyThrows
    public void removeAllHeart(){
        httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("product/removeAllHeart", HttpMethod.GET, null , ErrorResponse.class,false),null,success,true);
    }

    @SneakyThrows
    public List<GraphDataStringValue> getProductPriceTrackerInfo(PriceGraphType priceGraphType, Long productId, Long multiVariantId){
        return Arrays.stream(httpCallLogic.HttpCall("product/getProductPriceTrackerInfo", HttpMethod.GET, String.format("%s/%d/%d",priceGraphType,productId,multiVariantId) , GraphDataStringValue[].class,true)).toList();
    }

    @SneakyThrows
    public void addNewCustomProduct(CustomProduct customProduct){
        httpCallLogic.checkResponse(
                httpCallLogic.HttpCall("product/addNewCustomProduct", HttpMethod.POST, customProduct , ErrorResponse.class,false),null,success,true);
    }






}
