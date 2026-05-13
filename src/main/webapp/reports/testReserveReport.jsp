<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<!DOCTYPE html>
<html>
  <head>
    <title>Test Reserve Report Servlet</title>
    <link
      href="https://cdn.jsdelivr.net/npm/tailwindcss@2.2.19/dist/tailwind.min.css"
      rel="stylesheet"
    />
  </head>
  <body class="bg-gray-50 font-sans min-h-screen flex flex-col">
    <div class="flex-grow">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6">
        <h1 class="text-3xl font-bold text-gray-900">
          Test Reserve Report Servlet
        </h1>
        <p class="text-gray-500 mt-2">
          Click the link below to test the Reserve Report Servlet.
        </p>
        <a
          href="/4511_Project-1.0-SNAPSHOT/reserveReport"
          class="mt-4 inline-block px-4 py-2 bg-indigo-600 text-white rounded-lg hover:bg-indigo-700"
          >Go to Reserve Report</a
        >
      </div>
    </div>
    <jsp:include page="/common/footer.jsp"></jsp:include>
  </body>
</html>
