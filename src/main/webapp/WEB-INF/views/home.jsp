<%@ include file="/WEB-INF/views/shared/header.jspf" %>
<c:set var="app" value="${pageContext.request.contextPath}/app"/>
<c:set var="user" value="${sessionScope.user}"/>

<h1>Community Kitchen Co-op</h1>
<p>Members share a bakery kitchen: they earn credits by contributing and spend them on
    equipment time and ingredients.</p>

<c:choose>
    <c:when test="${empty user}">
        <div class="actions">
            <a class="button" href="${app}/login">Log in</a>
            <a class="button secondary" href="${app}/register">Create an account</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="cards">
            <a class="card" href="${app}/equipment/sessions">
                <h2>Equipment</h2>
                <p>Check in to an oven, mixer or proofer and check out when you're done.
                    You need a training for that kind of equipment. Time is charged per minute.</p>
            </a>
            <a class="card" href="${app}/inventory">
                <h2>Inventory</h2>
                <p>Donate ingredients to earn credits, or record what you used for your own baking.</p>
            </a>
            <a class="card" href="${app}/ledger/statement">
                <h2>My statement</h2>
                <p>Your credits and debits by month, your balance, and what to settle within
                    10 days after the month ends.</p>
            </a>

            <c:if test="${user.canScheduleTraining()}">
                <a class="card" href="${app}/training">
                    <h2>Training</h2>
                    <p>Schedule sessions and record who attended. Attending qualifies members for that
                        equipment, and you earn credits for each session you run.</p>
                </a>
            </c:if>

            <c:if test="${user.canRegisterEquipment()}">
                <a class="card" href="${app}/maintenance">
                    <h2>Maintenance</h2>
                    <p>See alerts from usage and sensors, take a task and log your minutes to earn credits.</p>
                </a>
                <a class="card" href="${app}/equipment/register">
                    <h2>Register equipment</h2>
                    <p>Add a new machine with its hourly rate and service interval.</p>
                </a>
            </c:if>

            <c:if test="${user.canScheduleTraining() or user.canRegisterEquipment()}">
                <a class="card" href="${app}/maintenance/report">
                    <h2>Activity report</h2>
                    <p>Credits you earned this month, equipment status and stock levels.</p>
                </a>
            </c:if>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/views/shared/footer.jspf" %>