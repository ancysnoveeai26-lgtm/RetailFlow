
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { ApiService } from './api.service';

type Category = { categoryId:number; categoryName:string; description:string; active:boolean };
type Product = { productId:number; sku:string; productName:string; category:{categoryId:number}; unitPrice:number; stockQuantity:number; description:string; active:boolean };
type Customer = { customerId:number; customerCode:string; fullName:string; email:string; phone:string; billingAddress:string; shippingAddress:string };
type Order = { orderId:number; orderNumber:string; customer:{fullName:string}; orderDate:string; orderStatus:string; subtotal:number; taxAmount:number; grandTotal:number; items:any[] };

type DashboardSummary = {
  totalOrders:number;
  pendingOrders:number;
  confirmedOrders:number;
  cancelledOrders:number;
  fulfilledOrders:number;
  totalSales:number;
  totalProducts:number;
};

type MonthlySale = {
  month:string;
  sales:number;
};

@Component({
 selector:'app-root',
 standalone:true,
 imports:[CommonModule,FormsModule],
 templateUrl:'./app.component.html'
})
export class AppComponent implements OnInit {

 tab='dashboard';
 loading=false;
 error='';
 notice='';

 categories:Category[]=[];
 products:Product[]=[];
 customers:Customer[]=[];
 orders:Order[]=[];

 // DASHBOARD STATISTICS

 dashboardSummary:DashboardSummary = {
  totalOrders:0,
  pendingOrders:0,
  confirmedOrders:0,
  cancelledOrders:0,
  fulfilledOrders:0,
  totalSales:0,
  totalProducts:0
 };

 // MONTHLY SALES DATA

 monthlySales:MonthlySale[]=[];

 search='';
 editingId:number|null=null;

 editingOrderId:number|null=null;
 editingOrderLines:any[]=[];
 removedOrderItemIds:number[]=[];
 savingOrder=false;

 categoryForm:any={categoryName:'',description:'',active:true};
 productForm:any={sku:'',productName:'',categoryId:'',unitPrice:0,stockQuantity:0,description:'',active:true};
 customerForm:any={customerCode:'',fullName:'',email:'',phone:'',billingAddress:'',shippingAddress:''};
 orderForm:any={customerId:'',lines:[{productId:'',quantity:1}]};

 constructor(private api:ApiService){}

 ngOnInit(){
  this.refresh();
 }

 // LOAD ALL DATA INCLUDING DASHBOARD AND MONTHLY SALES

 refresh(){
  this.loading=true;
  this.error='';

  let done=0;

  const finish=()=>{
   done++;
   if(done===6)this.loading=false;
  };

  this.api.get<Category[]>('categories').subscribe({
   next:x=>this.categories=x,
   error:e=>this.fail(e),
   complete:finish
  });

  this.api.get<Product[]>('products').subscribe({
   next:x=>this.products=x,
   error:e=>this.fail(e),
   complete:finish
  });

  this.api.get<Customer[]>('customers').subscribe({
   next:x=>this.customers=x,
   error:e=>this.fail(e),
   complete:finish
  });

  this.api.get<Order[]>('orders').subscribe({
   next:x=>this.orders=x,
   error:e=>this.fail(e),
   complete:finish
  });

  this.api.get<DashboardSummary>('dashboard/summary').subscribe({
   next:x=>this.dashboardSummary=x,
   error:e=>this.fail(e),
   complete:finish
  });

  // LOAD MONTHLY SALES

  this.api.get<MonthlySale[]>('dashboard/monthly-sales').subscribe({
   next:x=>this.monthlySales=x,
   error:e=>this.fail(e),
   complete:finish
  });
 }

 fail(e:any){
  this.loading=false;
  this.error=e?.error?.message||
   'Could not connect to the backend. Check that Spring Boot and MySQL are running.';
 }

 setTab(t:string){
  this.tab=t;
  this.search='';
  this.notice='';
  this.error='';
 }

 get filteredProducts(){
  return this.products.filter(x=>
   (x.productName+' '+x.sku).toLowerCase().includes(this.search.toLowerCase())
  );
 }

 get filteredCategories(){
  return this.categories.filter(x=>
   x.categoryName.toLowerCase().includes(this.search.toLowerCase())
  );
 }

 get filteredCustomers(){
  return this.customers.filter(x=>
   (x.fullName+' '+x.customerCode).toLowerCase().includes(this.search.toLowerCase())
  );
 }

 // SALES FROM BACKEND

 get totalSales(){
  return this.dashboardSummary.totalSales;
 }

 // MONTHLY SALES CHART CALCULATIONS

 get maxMonthlySales():number{
  return Math.max(
   ...this.monthlySales.map(x=>Number(x.sales)),
   0
  );
 }

 barHeight(sales:number):number{
  if(this.maxMonthlySales===0)return 0;

  return Math.max(
   (sales/this.maxMonthlySales)*100,
   3
  );
 }

 categoryName(id:number|undefined){
  return this.categories.find(c=>c.categoryId===id)?.categoryName||'—';
 }

 get filteredOrders(){
  return this.orders.filter(x=>
   (x.orderNumber+' '+x.orderStatus+' '+(x.customer?.fullName||''))
    .toLowerCase().includes(this.search.toLowerCase())
  );
 }

 // CATEGORY FUNCTIONS

 saveCategory(){
  const req=this.categoryForm;

  const call=this.editingId
   ?this.api.put('categories',this.editingId,req)
   :this.api.post('categories',req);

  call.subscribe({
   next:()=>{
    this.notice='Category saved successfully';
    this.resetForms();
    this.refresh();
   },
   error:e=>this.fail(e)
  });
 }

 editCategory(x:Category){
  this.editingId=x.categoryId;
  this.categoryForm={...x};
  this.tab='category-form';
 }

 deleteCategory(id:number){
  if(confirm('Delete this category?')){
   this.api.delete('categories',id).subscribe({
    next:()=>{
     this.notice='Category deleted';
     this.refresh();
    },
    error:e=>this.fail(e)
   });
  }
 }

 // PRODUCT FUNCTIONS

 saveProduct(){
  const req={
   ...this.productForm,
   category:{categoryId:Number(this.productForm.categoryId)},
   unitPrice:Number(this.productForm.unitPrice),
   stockQuantity:Number(this.productForm.stockQuantity)
  };

  const call=this.editingId
   ?this.api.put('products',this.editingId,req)
   :this.api.post('products',req);

  call.subscribe({
   next:()=>{
    this.notice='Product saved successfully';
    this.resetForms();
    this.refresh();
   },
   error:e=>this.fail(e)
  });
 }

 editProduct(x:Product){
  this.editingId=x.productId;
  this.productForm={...x,categoryId:x.category.categoryId};
  this.tab='product-form';
 }

 deleteProduct(id:number){
  if(confirm('Delete this product?')){
   this.api.delete('products',id).subscribe({
    next:()=>{
     this.notice='Product deleted';
     this.refresh();
    },
    error:e=>this.fail(e)
   });
  }
 }

 // CUSTOMER FUNCTIONS

 saveCustomer(){
  const call=this.editingId
   ?this.api.put('customers',this.editingId,this.customerForm)
   :this.api.post('customers',this.customerForm);

  call.subscribe({
   next:()=>{
    this.notice='Customer saved successfully';
    this.resetForms();
    this.refresh();
   },
   error:e=>this.fail(e)
  });
 }

 editCustomer(x:Customer){
  this.editingId=x.customerId;
  this.customerForm={...x};
  this.tab='customer-form';
 }

 deleteCustomer(id:number){
  if(confirm('Delete this customer?')){
   this.api.delete('customers',id).subscribe({
    next:()=>{
     this.notice='Customer deleted';
     this.refresh();
    },
    error:e=>this.fail(e)
   });
  }
 }

 // CREATE ORDER FUNCTIONS

 addLine(){
  this.orderForm.lines.push({productId:'',quantity:1});
 }

 removeLine(i:number){
  if(this.orderForm.lines.length>1){
   this.orderForm.lines.splice(i,1);
  }
 }

 createOrder(){
  const body={
   customerId:Number(this.orderForm.customerId),
   items:this.orderForm.lines.map((x:any)=>({
    productId:Number(x.productId),
    quantity:Number(x.quantity)
   }))
  };

  this.api.post<Order>('orders',body).subscribe({
   next:o=>{
    this.notice=`Order ${o.orderNumber} created. Total: ₹${o.grandTotal}`;
    this.resetForms();
    this.refresh();
    this.tab='orders';
   },
   error:e=>this.fail(e)
  });
 }

 // EDIT EXISTING ORDER

 editOrder(o:Order){

  if(o.orderStatus!=='DRAFT'){
   this.error='Only DRAFT orders can be edited.';
   return;
  }

  this.error='';
  this.notice='';
  this.loading=true;

  this.editingOrderId=o.orderId;
  this.editingOrderLines=[];
  this.removedOrderItemIds=[];

  this.api.get<Order>(`orders/${o.orderId}`).subscribe({

   next:order=>{

    this.editingOrderLines=order.items.map((item:any)=>({
     orderItemId:item.orderItemId,
     productId:item.product.productId,
     quantity:item.quantity
    }));

    this.tab='edit-order';
    this.loading=false;
   },

   error:e=>{
    this.loading=false;
    this.fail(e);
   }
  });
 }

 addEditLine(){
  this.editingOrderLines.push({
   orderItemId:null,
   productId:'',
   quantity:1
  });
 }

 removeEditLine(index:number){

  const line=this.editingOrderLines[index];

  if(line.orderItemId){
   this.removedOrderItemIds.push(line.orderItemId);
  }

  this.editingOrderLines.splice(index,1);
 }

 saveOrderChanges(){

  if(this.editingOrderId===null)return;

  if(this.editingOrderLines.length===0){
   this.error='An order must contain at least one product.';
   return;
  }

  const operations:any[]=[];

  for(const line of this.editingOrderLines){

   const body={
    productId:Number(line.productId),
    quantity:Number(line.quantity)
   };

   if(line.orderItemId){

    operations.push(
     this.api.put('orders/items',line.orderItemId,body)
    );

   }else{

    operations.push(
     this.api.post(`orders/${this.editingOrderId}/items`,body)
    );
   }
  }

  for(const itemId of this.removedOrderItemIds){

   operations.push(
    this.api.delete('orders/items',itemId)
   );
  }

  this.savingOrder=true;
  this.error='';

  forkJoin(operations).subscribe({

   next:()=>{

    this.savingOrder=false;
    this.notice='Order updated successfully! Totals have been recalculated.';

    this.editingOrderId=null;
    this.editingOrderLines=[];
    this.removedOrderItemIds=[];

    this.refresh();
    this.tab='orders';
   },

   error:e=>{
    this.savingOrder=false;
    this.fail(e);
   }
  });
 }

 // ORDER STATUS

 changeStatus(o:Order,status:string){

  this.api.put<Order>('orders',o.orderId+'/status',{status}).subscribe({

   next:updated=>{
    o.orderStatus=updated.orderStatus;
    this.notice=`Order status changed to ${status}`;
    this.refresh();
   },

   error:e=>{
    this.fail(e);
    this.refresh();
   }
  });
 }

 // RESET FUNCTIONS

 resetForms(){

  this.editingId=null;
  this.editingOrderId=null;
  this.editingOrderLines=[];
  this.removedOrderItemIds=[];

  this.categoryForm={
   categoryName:'',
   description:'',
   active:true
  };

  this.productForm={
   sku:'',
   productName:'',
   categoryId:'',
   unitPrice:0,
   stockQuantity:0,
   description:'',
   active:true
  };

  this.customerForm={
   customerCode:'',
   fullName:'',
   email:'',
   phone:'',
   billingAddress:'',
   shippingAddress:''
  };

  this.orderForm={
   customerId:'',
   lines:[{productId:'',quantity:1}]
  };
 }

 cancelEdit(){
  this.resetForms();
  this.tab='dashboard';
 }

 money(n:number){
  return Number(n||0).toLocaleString('en-IN',{
   style:'currency',
   currency:'INR'
  });
 }

}
