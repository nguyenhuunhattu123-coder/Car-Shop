<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<head>
    <link rel="stylesheet" href="Frontend/css/searchResult.css">
    <script src="Frontend/js/jquery.min.js"></script>
    <script src="Frontend/js/responsiveslides.min.js"></script>
    <script src="js/client/accounting.js"></script>
    <script src="<c:url value='/js/client/store.js'/>" ></script>
</head>

<script type="text/javascript">
    $(document).ready(function() {
        $(".grid_1_of_4 .changeToVND").each(function() {
            var value = accounting.formatMoney($(this).text())+ ' VND';
            $(this).html(value);
        });
    });
</script>

<body>
    <div class="clear"> </div>
    <div class="wrap">
        <div class="content">
            <div class="content-grids">

                <c:if test="${empty list}">
                    <div class="section group">
                        <h4>Không tìm thấy kết quả nào</h4>
                    </div>
                </c:if>

                <c:if test="${not empty list}">
                    <div class="section group">
                        <c:forEach var="sanpham" items="${list}" varStatus="loop">
                            <div class="grid_1_of_4 images_1_of_4 products-info" style=" width: 232px; height: 400px;">
                                <a href="<c:url value='/sp?id=${sanpham.id}'/>">
                                    <img style="width: 225px; height: 230px" src="<c:url value='/img/${sanpham.id}.png'/>">
                                    <h3 style="font-weight: bold; height: 44px">${sanpham.tenSanPham}</h3>
                                </a>
                                <h3 class="changeToVND">${sanpham.donGia}</h3>
                                <button onClick="addToCart(${sanpham.id})" class="btn btn-warning">
                                    <span class="glyphicon glyphicon-shopping-cart pull-center"></span> Giỏ hàng
                                </button>
                            </div>

                            <c:if test="${(loop.index + 1) % 4 == 0 && !loop.last}">
                                </div><div class="section group">
                            </c:if>
                        </c:forEach>
                    </div>
                </c:if>

                <c:if test="${not empty list}">
                    <div class="paging">
                        <c:if test="${currentPage != 1}">
                            <a href="<c:url value='/store?page=${currentPage-1}&range=${range}&brand=${brand}&manufactor=${manufactor}&soChoNgoi=${soChoNgoi}'/>">Back</a>
                        </c:if>

                        <c:forEach var="pag" items="${pageList}">
                            <c:if test="${currentPage == pag}">
                                <a class="current">${pag}</a>
                            </c:if>
                            <c:if test="${currentPage != pag}">
                                <a href="<c:url value='/store?page=${pag}&range=${range}&brand=${brand}&manufactor=${manufactor}&soChoNgoi=${soChoNgoi}'/>">${pag}</a>
                            </c:if>
                        </c:forEach>

                        <c:if test="${currentPage != totalPage}">
                            <a href="<c:url value='/store?page=${currentPage+1}&range=${range}&brand=${brand}&manufactor=${manufactor}&soChoNgoi=${soChoNgoi}'/>">Next</a>
                        </c:if>
                    </div>
                </c:if>
            </div>

            <div class="content-sidebar">
                <h4>Lọc sản phẩm</h4>
                <form action="<c:url value='/store'/>" method="GET">
                    <p>Mức giá</p>
                    <div class="select-range">
                        <select name="range" class="form-control">
                            <option value="">Tất cả giá</option>
                            <option value="duoi-200-trieu">Dưới 200 triệu</option>
                            <option value="200-trieu-den-400-trieu">200 triệu đến 400 triệu</option>
                            <option value="400-trieu-den-600-trieu">400 triệu - 600 triệu</option>
                            <option value="600-trieu-den-900-trieu">600 triệu - 900 triệu</option>
                            <option value="tren-900-trieu">Trên 900 triệu</option>
                        </select>
                    </div>

                    <p>Hãng sản xuất</p>
                    <div class="select-range">
                        <select name="manufactor" class="form-control">
                            <option value="">Tất cả nhà sản xuất</option>
                            <c:forEach var="manu" items="${hangsx}">
                                <option value="${manu}">${manu}</option>
                            </c:forEach>
                        </select>
                    </div>

                    <p>Số Chỗ Ngồi</p>
                    <div class="select-range">
                        <select name="soChoNgoi" class="form-control">
                            <option value="">Tất cả chỗ ngồi</option>
                            <c:forEach var="soCho" items="${pinSet}">
                                <option value="${soCho}">${soCho}</option>
                            </c:forEach>
                        </select>
                    </div>

                    <input type="hidden" name="brand" value="${brand}">
                    <input class="search-submit" type="submit" value="Lọc sản phẩm">
                </form>
            </div>
        </div>
        <div class="clear"> </div>
    </div>
</body>