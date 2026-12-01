
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">

    <jsp:include page="/WEB-INF/views/partials/head.jsp" />

    <body>

        <jsp:include page="/WEB-INF/views/partials/navbar.jsp" />

        <main class="main-content">
            <jsp:include page="${requestScope.contentPage}" />
        </main>

        <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

    </body>
</html>
