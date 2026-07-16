import { CheckCircle2, CircleX, ReceiptText } from 'lucide-react'
import { Link, useSearchParams } from 'react-router-dom'

export function VnPayReturnPage() {
  const [searchParams] = useSearchParams()
  const successful = searchParams.get('status') === 'success'
  const reference = searchParams.get('reference')
  const paymentType = searchParams.get('type')
  const destination = paymentType === 'DEPOSIT' ? '/tenant/applications/new' : '/tenant/payments'

  return (
    <section className="vnpay-return-page">
      <div className={`vnpay-return-card ${successful ? 'is-success' : 'is-failed'}`}>
        <span className="vnpay-return-icon">
          {successful ? <CheckCircle2 size={38} /> : <CircleX size={38} />}
        </span>
        <p className="eyebrow">Kết quả thanh toán VNPay</p>
        <h1>{successful ? 'Thanh toán thành công' : 'Thanh toán chưa thành công'}</h1>
        <p>
          {successful
            ? 'Hệ thống đã xác thực chữ ký VNPay và cập nhật giao dịch của bạn.'
            : 'Giao dịch chưa được ghi nhận thanh toán. Bạn có thể quay lại và thử lại hoặc dùng chế độ mock.'}
        </p>
        {reference ? (
          <div className="vnpay-reference">
            <ReceiptText size={18} />
            <span>Mã tham chiếu</span>
            <strong>{reference}</strong>
          </div>
        ) : null}
        <div className="vnpay-return-actions">
          <Link to={destination} className="primary-button">Xem giao dịch</Link>
          <Link to="/" className="secondary-button">Về trang chủ</Link>
        </div>
      </div>
    </section>
  )
}
