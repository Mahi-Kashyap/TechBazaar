function updateQuantity(btn, update) {
				var cartItem = btn.closest(".cart-row");

				var cartId = cartItem.getAttribute('data-id');

				var unitPrice = cartItem.querySelector(".price-per-unit").value;
				var finalPrice = cartItem.querySelector(".final-price").value;
				// alert(unitPrice);

				var qtyElement = cartItem.querySelector(".qty");
				let qty = parseInt(qtyElement.innerText);

				qty = qty + update;
				if (qty < 1) {
					qty = 1;
				} else if (qty > 5) {
					qty = 5;
					alert("You can only 5 quantity of this item");
				}

				

				fetch('/UpdateQuantity/' + cartId + '?quantity=' + qty, {
					method : 'POST'
				})
				.then(res => res.json())
				.then(data => {
						if(data.err)
							{
								alert(data.err);
								qty = data.quantity;
							}
						else
							{
							//update UI at real time 

							qtyElement.innerText = qty;
							cartItem.querySelector(".updated-unit-price").innerText = parseFloat(qty).toFixed(1)
									* unitPrice;
							cartItem.querySelector(".updated-final-price").innerText = parseFloat(qty).toFixed(1)
									* finalPrice;
							
							document.getElementById("totalPrice").innerText ="₹" + parseFloat(data.totalPrice).toFixed(1);	
							document.getElementById("discount").innerText = "- ₹" + parseFloat((data.totalPrice - data.finalPrice).toFixed(1));	
							document.getElementById("finalPrice").innerText ="₹" + parseFloat(data.finalPrice).toFixed(1);
							}
				})

				.catch(err => alert(err.message));
			}
			
			
			
			
			
			
			function updateBuyNowQuantity(update)
						{
							var qtyElement = document.getElementById("buyNowQuantity");
							var pricePerUnit = parseFloat(document.getElementById("price-per-unit").value);
							var finalPrice = parseFloat(document.getElementById("final-price").value);
							
							let qty = parseInt(qtyElement.innerText);
							qty = qty + update;
							
							if (qty < 1) {
								qty = 1;
							} else if (qty > 5) {
								qty = 5;
								alert("You can only 5 quantity of this item");
							}
							
							
							qtyElement.innerText = qty;
							
							document.getElementById("qty").value = qty;
							
							// most important for url qty update
							const url = new URL(window.location.href);
							url.searchParams.set("qty",qty);
							window.history.replaceState({}, '', url);
							
							document.getElementById("updated-unit-price").innerText = parseFloat(qty * pricePerUnit).toFixed(1);
							document.getElementById("updated-final-price").innerText = parseFloat(qty * finalPrice).toFixed(1);
							
							let shippingCharge = parseFloat(document.getElementById("shippingCharge").innerText);
							document.getElementById("totalPrice").innerText ="₹" +  parseFloat(qty * pricePerUnit).toFixed(1);
							document.getElementById("discount").innerText ="₹" +  parseFloat(qty *pricePerUnit - qty * finalPrice).toFixed(1);
							document.getElementById("finalPrice").innerText ="₹" +  parseFloat(qty * finalPrice + shippingCharge).toFixed(1);
						}
						function placeOrder()
						{
							let form = document.getElementById("orderform");
							let formData = new URLSearchParams(new FormData(form));
							
							fetch('/place-order',{
								method : 'POST',
								body : formData
							})
							.then(res => res.json())
							.then(data => {
								if(data.status === "FAILED")
								{
									alert(data.message);
								}
								
								if(data.status === "COD_SUCCESS")
								{
										alert("Order Placed Successfully....");
										window.location.href = "/Orders";
								}
								if(data.status === "ONLINE")
								{
										var options = {
												key : data.key ,
												amount : data.amount,
												currency : "INR",
												order_id : data.razorpayOrderId,
												handler : function(response){
													fetch('/verify-payment',{
														method : 'POST',
														headers : {"Content-Type" : "application/json"},
														body : JSON.stringify(response)
													})
													.then(res => res.text())
													.then(data =>{
														alert(data);
														window.location.href="/Orders";
													})
													.catch(err=>alert(err.message));
												}
										};
										
										var rzp = new Razorpay(options);
										rzp.open();
										
									}
							});
						}