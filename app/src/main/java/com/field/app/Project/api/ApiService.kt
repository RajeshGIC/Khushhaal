package com.field.app.Project.api

import SaleOrderResponse
import com.field.app.Project.model.request.AccountLedgerRequest
import com.field.app.Project.model.request.AddTourRequest
import com.field.app.Project.model.request.CityRequest
import com.field.app.Project.model.request.DistributorRequest
import com.field.app.Project.model.request.DivisionRequest
import com.field.app.Project.model.request.ItemsNotBilledRequest
import com.field.app.Project.model.request.LoginRequest
import com.field.app.Project.model.request.LogoutRequest
import com.field.app.Project.model.request.LogoutResponse
import com.field.app.Project.model.request.PartiesNotBilledRequest
import com.field.app.Project.model.request.PendingOrderRequest
import com.field.app.Project.model.request.SaleOrderPlaceRequest
import com.field.app.Project.model.request.SaleOrderRequest
import com.field.app.Project.model.request.SaleReportRequest
import com.field.app.Project.model.request.StaffWiseItemRequest
import com.field.app.Project.model.request.StateRequest
import com.field.app.Project.model.response.AccountLedgerResponse
import com.field.app.Project.model.response.CityResponse
import com.field.app.Project.model.response.CommonResponse
import com.field.app.Project.model.response.DistributorResponse
import com.field.app.Project.model.response.DivisionResponse
import com.field.app.Project.model.response.ItemsNotBilledResponse
import com.field.app.Project.model.response.LoginResponse
import com.field.app.Project.model.response.PartiesNotBilledResponse
import com.field.app.Project.model.response.PendingOrderResponse
import com.field.app.Project.model.response.SaleOrderPlaceResponse
import com.field.app.Project.model.response.SaleReportResponse
import com.field.app.Project.model.response.StaffWiseItemResponse
import com.field.app.Project.model.response.StateResponse
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST

interface ApiService {

    @Headers("Content-Type: application/json")
    @POST("LOGINNew")
    fun login(  @Body request: LoginRequest ): Call<LoginResponse>

    @Headers("Content-Type: application/json")
    @POST("Userlogout")
    fun logout(@Body request: LogoutRequest ): Call<LogoutResponse>

    @Headers("Content-Type: application/json")
    @POST("PartyListAgainstStaff")
    fun getDistributors(@Body request: DistributorRequest): Call<DistributorResponse>

    @Headers("Content-Type: application/json")
    @POST("Get_StateAPI")
    fun getStateList( @Body request: StateRequest): Call<StateResponse>

    @Headers("Content-Type: application/json")
    @POST("Get_CityAPI")
    fun getCityList( @Body request: CityRequest): Call<CityResponse>


    @Headers("Content-Type: application/json")
    @POST("AddTourAPI")
    fun addTour( @Body request: AddTourRequest): Call<CommonResponse>

    @Headers("Content-Type: application/json")
    @POST("GetSaleReport")
    fun getSaleReport(  @Body request: SaleReportRequest): Call<SaleReportResponse>

    @Headers("Content-Type: application/json")
    @POST("StaffWiseItemList")
    fun getStaffWiseItemList( @Body request: StaffWiseItemRequest): Call<StaffWiseItemResponse>

    @Headers("Content-Type: application/json")
    @POST("SaleOrderPlace")
    fun placeSaleOrder(@Body request: SaleOrderPlaceRequest): Call<SaleOrderPlaceResponse>

    @Headers("Content-Type: application/json")
    @POST("GetStaffItemDivisionList")
    fun getStaffItemDivisionList( @Body request: DivisionRequest): Call<DivisionResponse>

    @Headers("Content-Type: application/json")
    @POST("SaleOrderList")
    fun getSaleOrderList( @Body request: SaleOrderRequest): Call<SaleOrderResponse>

    @Headers("Content-Type: application/json")
    @POST("GetPendingOrders")
    fun getPendingOrders( @Body request: PendingOrderRequest): Call<PendingOrderResponse>

    @Headers("Content-Type: application/json")
    @POST("PartiesNotBilled")
    fun getPartiesNotBilled(    @Body request: PartiesNotBilledRequest): Call<PartiesNotBilledResponse>

    @Headers("Content-Type: application/json")
    @POST("ItemsNotBilled")
    fun getItemsNotBilled(  @Body request: ItemsNotBilledRequest): Call<ItemsNotBilledResponse>

    @Headers("Content-Type: application/json")
    @POST("Get_account_ledger")
    fun getAccountLedger(      @Body request: AccountLedgerRequest): Call<AccountLedgerResponse>


}
