// Hàm thêm sản phẩm vào giỏ hàng
function addToCart(id) {
	$.ajax({
		type: "GET",
		url: "/carshop/api/gio-hang/addSanPham?id=" + id, // Sử dụng relative path hợp lệ
		success: function(result){
			// Kiểm tra cả trường hợp result.status là kiểu boolean hoặc chuỗi "false"
			if (result.status === false || result.status === "false") {
				window.alert("Sản phẩm đang hết hàng, quý khách vui lòng quay lại sau");
			} else {
				window.alert("Đã thêm sản phẩm vào giỏ hàng thành công!");
			}
		},
		error: function(e) {
			alert("Không thể kết nối tới máy chủ hoặc lỗi hệ thống.");
			console.log("Error: ", e);
		}
	});
}

$(document).ready(function(){
	// Chạy đồng thời 2 hàm lấy dữ liệu khi trang web load xong
	ajaxGetProducts();
	ajaxGetCategories();

	// 1. Hàm lấy danh sách sản phẩm và đổ ra màn hình chính
	function ajaxGetProducts(){
		$.ajax({
			type: "GET",
			url: "/carshop/api/san-pham/products", // Sử dụng relative path linh hoạt
			success: function(result){
				if (!result || result.length === 0) {
					$('.content-grids').append('<p style="padding:15px;">Hiện tại chưa có xe nào được cập nhật.</p>');
					return;
				}

				var content = '';
				var section = '<div class="section group">';
				var endsection = '</div><br>';

				$.each(result, function(i, sanpham){
					// Tạo khối HTML cho từng sản phẩm (Đã sửa các thẻ <a> đóng lỗi)
					var productHtml = '<div class="grid_1_of_4 images_1_of_4 products-info">' +
						'<a href="sp?id=' + sanpham.id + '">' +
						'<img style="width: 300px; height: 238px" src="/carshop/img/' + sanpham.id + '.png" onerror="this.src=\'Frontend/img/slider1.jpg\'">' +
						'<h3 style="font-weight: bold; height: 40px; overflow: hidden;">' + sanpham.tenSanPham + '</h3>' +
						'</a>' + // Sửa thẻ đóng </a> chuẩn xác tại đây
						'<h3>' + accounting.formatMoney(sanpham.donGia) + ' VND</h3>' +
						'<button onClick="addToCart(' + sanpham.id + ')" class="btn btn-warning">' +
						'<span class="glyphicon glyphicon-shopping-cart"></span> Giỏ hàng</button>' +
						'<h3></h3>' +
						'</div>';

					if (i !== result.length - 1) {
						if (i % 4 === 0) {
							content = productHtml;
						} else {
							content = content + productHtml;
							if (i % 4 === 3) {
								content = section + content + endsection;
								$('.content-grids').append(content);
								content = ''; // Reset content
							}
						}
					} else {
						// Sản phẩm cuối cùng trong danh sách
						if (i % 4 === 0) {
							content = productHtml;
						} else {
							content = content + productHtml;
						}
						content = section + content + endsection;
						$('.content-grids').append(content);
					}
				});
			},
			error: function(e){
				console.log("Error loading products: ", e);
			}
		});
	}

	// 2. BỔ SUNG: Hàm lấy danh mục sản phẩm đổ vào Sidebar (Sửa lỗi mất/undefined danh mục)
	function ajaxGetCategories(){
		$.ajax({
			type: "GET",
			url: "/carshop/api/danh-muc/all", // Đảm bảo Backend có API RestController này trả về danh sách DanhMucs
			// Nếu Backend chưa viết API, AJAX này sẽ dùng Model dữ liệu tĩnh từ listDanhMuc
			success: function(result){
				$('#danhmuc').empty();
				if (result && result.length > 0) {
					$.each(result, function(i, danhmuc){
						// Khớp chính xác thuộc tính 'tenDanhMuc' trong DanhMuc.java
						$('#danhmuc').append('<li><a href="/carshop/store?brand=' + encodeURIComponent(danhmuc.tenDanhMuc) + '">' + danhmuc.tenDanhMuc + '</a></li>');
					});
				}
			},
			error: function(e){
				console.log("Lưu ý: API /api/danh-muc/all chưa được cấu hình hoặc phản hồi lỗi.");
			}
		});
	}
});